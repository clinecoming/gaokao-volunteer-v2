package com.volunteer.gaokao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.volunteer.gaokao.dto.RecommendationRequest;
import com.volunteer.gaokao.entity.ScoreLine;
import com.volunteer.gaokao.entity.School;
import com.volunteer.gaokao.service.RecommendationService;
import com.volunteer.gaokao.service.ScoreLineService;
import com.volunteer.gaokao.service.SchoolService;
import com.volunteer.gaokao.vo.RecommendationItemVO;
import com.volunteer.gaokao.vo.RecommendationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationServiceImpl implements RecommendationService {

    private final ScoreLineService scoreLineService;
    private final SchoolService schoolService;

    // 冲稳保规则: 分差 = 用户分数 - 院校最低分
    //  [-30, 0)  → 冲
    //  [0, 20]   → 稳
    //  > 20      → 保
    private static final int CHONG_MIN = -30;
    private static final int WEN_MAX = 20;

    @Override
    public RecommendationResponse recommend(RecommendationRequest req) {
        // 1. 查询最近年份的院校分数线
        LambdaQueryWrapper<ScoreLine> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScoreLine::getProvince, req.getProvince())
               .eq(ScoreLine::getSubjectType, req.getSubjectType())
               .isNull(ScoreLine::getMajorId) // 取院校线
               .orderByDesc(ScoreLine::getYear);
        List<ScoreLine> lines = scoreLineService.list(wrapper);

        // 按 schoolId 取最新一条
        Map<Long, ScoreLine> latestBySchool = new HashMap<>();
        for (ScoreLine line : lines) {
            latestBySchool.putIfAbsent(line.getSchoolId(), line);
        }

        // 2. 计算分差并分组
        List<RecommendationItemVO> chong = new ArrayList<>();
        List<RecommendationItemVO> wen = new ArrayList<>();
        List<RecommendationItemVO> bao = new ArrayList<>();

        for (Map.Entry<Long, ScoreLine> e : latestBySchool.entrySet()) {
            ScoreLine line = e.getValue();
            int gap = req.getScore() - line.getMinScore();
            School school = schoolService.getById(line.getSchoolId());
            if (school == null) continue;

            RecommendationItemVO item = RecommendationItemVO.builder()
                    .schoolId(school.getId())
                    .schoolName(school.getName())
                    .latestMinScore(line.getMinScore())
                    .scoreGap(gap)
                    .build();

            if (gap >= CHONG_MIN && gap < 0) {
                item.setStrategy("冲");
                item.setReason("分差 " + gap + " 分，接近院校最低线，有机会冲刺");
                chong.add(item);
            } else if (gap >= 0 && gap <= WEN_MAX) {
                item.setStrategy("稳");
                item.setReason("分差 " + gap + " 分，较为稳妥，录取概率大");
                wen.add(item);
            } else if (gap > WEN_MAX) {
                item.setStrategy("保");
                item.setReason("分差 " + gap + " 分，远超院校线，作为保底");
                bao.add(item);
            }
        }

        // 3. 排序: 分差小的在前（冲-接近的优先，稳-居中的优先，保-足够但不过分浪费）
        chong.sort(Comparator.comparingInt(RecommendationItemVO::getScoreGap).reversed());
        wen.sort(Comparator.comparingInt(RecommendationItemVO::getScoreGap).reversed());
        bao.sort(Comparator.comparingInt(RecommendationItemVO::getScoreGap));

        return RecommendationResponse.builder()
                .userScore(req.getScore())
                .chong(chong.stream().limit(10).collect(Collectors.toList()))
                .wen(wen.stream().limit(10).collect(Collectors.toList()))
                .bao(bao.stream().limit(10).collect(Collectors.toList()))
                .strategyDescription("冲稳保规则：分差[-30,0)为冲、[0,20]为稳、>20为保。"
                        + "数据为演示数据，仅展示工程链路，不代表真实录取概率。")
                .build();
    }
}
