package com.volunteer.gaokao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.volunteer.gaokao.dto.RecommendationRequest;
import com.volunteer.gaokao.entity.MajorGroup;
import com.volunteer.gaokao.entity.School;
import com.volunteer.gaokao.entity.ScoreSegment;
import com.volunteer.gaokao.mapper.MajorGroupMapper;
import com.volunteer.gaokao.mapper.ScoreSegmentMapper;
import com.volunteer.gaokao.mapper.SchoolMapper;
import com.volunteer.gaokao.service.RecommendationService;
import com.volunteer.gaokao.vo.RecommendationItemVO;
import com.volunteer.gaokao.vo.RecommendationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 四川新高考(2025) 冲稳保推荐引擎
 *
 * 规则依据：
 * 1. "3+1+2" 选科：物理/历史首选 + 4选2再选
 * 2. 投档单位 = 院校专业组（每所学校按选科要求分成若干专业组）
 * 3. 平行志愿按位次投档（分数优先、遵循志愿）
 * 4. 冲稳保按位次差判定（位次法，非分数法）
 *
 * 位次法冲稳保规则（依据用户位次 userRank 与专业组最低位次 groupMinRank）：
 *   groupMinRank * 0.95 <= userRank < groupMinRank  → 冲（略低于组线）
 *   groupMinRank <= userRank <= groupMinRank * 1.20 → 稳（位次刚好够）
 *   userRank > groupMinRank * 1.20                   → 保（位次富余充足）
 */
@Service
@RequiredArgsConstructor
public class RecommendationServiceImpl implements RecommendationService {

    private final MajorGroupMapper majorGroupMapper;
    private final ScoreSegmentMapper scoreSegmentMapper;
    private final SchoolMapper schoolMapper;

    private static final int MAX_CHONG = 15;
    private static final int MAX_WEN = 15;
    private static final int MAX_BAO = 15;

    @Override
    public RecommendationResponse recommend(RecommendationRequest req) {
        // 1. 确定用户位次：优先用传入 rank，否则用一分一段表按分数推算
        int userRank = req.getRank() != null ? req.getRank()
                : lookupRank(req.getScore(), req.getProvince(), req.getSubjectType());

        // 2. 选科过滤：专业组的选科要求需匹配用户首选科目 + 再选组合
        Set<String> userSubjects = new HashSet<>();
        userSubjects.add(req.getSubjectType());
        if (req.getElectives() != null) userSubjects.addAll(req.getElectives());

        LambdaQueryWrapper<MajorGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(MajorGroup::getMinRank)
               .orderByAsc(MajorGroup::getMinRank);
        List<MajorGroup> groups = majorGroupMapper.selectList(wrapper);

        List<RecommendationItemVO> chong = new ArrayList<>();
        List<RecommendationItemVO> wen = new ArrayList<>();
        List<RecommendationItemVO> bao = new ArrayList<>();

        for (MajorGroup g : groups) {
            // 选科兼容性检查：组要求的所有科目都必须在用户科目中
            if (g.getSubjectReq() != null && !subjectsMatch(g.getSubjectReq(), userSubjects)) {
                continue;
            }
            School school = schoolMapper.selectById(g.getSchoolId());
            if (school == null) continue;

            int gMinRank = g.getMinRank();
            int rankGap = userRank - gMinRank; // 正数=用户位次靠后(够得着), 负数=不够

            RecommendationItemVO item = RecommendationItemVO.builder()
                    .schoolId(g.getSchoolId())
                    .schoolName(school.getName())
                    .groupId(g.getId())
                    .groupNo(g.getGroupNo())
                    .groupName(g.getName())
                    .subjectReq(g.getSubjectReq())
                    .planCount(g.getPlanCount())
                    .minScore(g.getMinScore())
                    .minRank(gMinRank)
                    .rankGap(rankGap)
                    .build();

            if (gMinRank * 0.95 <= userRank && userRank < gMinRank) {
                item.setStrategy("冲");
                item.setReason("你的位次约" + userRank + "，距该组去年最低位次" + gMinRank
                        + "差" + (-rankGap) + "名，可以冲刺");
                chong.add(item);
            } else if (userRank >= gMinRank && userRank <= gMinRank * 1.20) {
                item.setStrategy("稳");
                item.setReason("你的位次" + userRank + "在该组最低位次" + gMinRank
                        + "之内，较为稳妥");
                wen.add(item);
            } else if (userRank > gMinRank * 1.20) {
                item.setStrategy("保");
                item.setReason("你的位次" + userRank + "富余远超该组最低位次" + gMinRank
                        + "，作为保底");
                bao.add(item);
            }
        }

        return RecommendationResponse.builder()
                .userScore(req.getScore())
                .userRank(userRank)
                .chong(chong.stream().limit(MAX_CHONG).collect(Collectors.toList()))
                .wen(wen.stream().limit(MAX_WEN).collect(Collectors.toList()))
                .bao(bao.stream().limit(MAX_BAO).collect(Collectors.toList()))
                .strategyDescription(
                        "按四川2025新高考规则：院校专业组投档 + 位次法冲稳保。"
                        + "冲[位次差-5%内]、稳[位次富余20%内]、保[富余>20%]。"
                        + "总志愿上限45个。数据为演示数据，仅供参考。")
                .build();
    }

    /** 一分一段表：返回该分数及以上累计人数（即位次） */
    private int lookupRank(int score, String province, String subjectType) {
        LambdaQueryWrapper<ScoreSegment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScoreSegment::getProvince, province == null ? "四川" : province)
               .eq(ScoreSegment::getSubjectType, subjectType)
               .le(ScoreSegment::getScore, score)
               .orderByDesc(ScoreSegment::getScore)
               .last("LIMIT 1");
        ScoreSegment seg = scoreSegmentMapper.selectOne(wrapper);
        if (seg == null) return -1;
        // 若分数未精确命中，用最近的下一档位次近似
        return seg.getCumRank();
    }

    /** 选科匹配：组要求(如"物理+化学")是否都被用户选择覆盖 */
    private boolean subjectsMatch(String subjectReq, Set<String> userSubjects) {
        // 规范化：去掉"+""空格"，拆分科目
        String[] required = subjectReq.split("[+＋]");
        for (String r : required) {
            r = r.trim();
            if (r.isEmpty() || r.equals("不限")) continue;
            if (!userSubjects.contains(r)) return false;
        }
        return true;
    }
}
