package com.volunteer.gaokao;

import com.volunteer.gaokao.dto.RecommendationRequest;
import com.volunteer.gaokao.entity.MajorGroup;
import com.volunteer.gaokao.entity.ScoreSegment;
import com.volunteer.gaokao.mapper.MajorGroupMapper;
import com.volunteer.gaokao.mapper.ScoreSegmentMapper;
import com.volunteer.gaokao.mapper.SchoolMapper;
import com.volunteer.gaokao.service.impl.RecommendationServiceImpl;
import com.volunteer.gaokao.vo.RecommendationResponse;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class RecommendationServiceTest {

    private MajorGroup group(Long id, Long schoolId, String req, Integer minRank) {
        MajorGroup g = new MajorGroup();
        g.setId(id);
        g.setSchoolId(schoolId);
        g.setGroupNo("0" + id);
        g.setName("组" + id);
        g.setSubjectReq(req);
        g.setMinRank(minRank);
        return g;
    }

    private RecommendationServiceImpl buildService(List<MajorGroup> groups, List<ScoreSegment> segments) {
        MajorGroupMapper gm = Mockito.mock(MajorGroupMapper.class);
        ScoreSegmentMapper sm = Mockito.mock(ScoreSegmentMapper.class);
        SchoolMapper schm = Mockito.mock(SchoolMapper.class);
        when(gm.selectList(any())).thenReturn(groups);
        when(sm.selectOne(any())).thenReturn(segments.isEmpty() ? null : segments.get(0));
        // mock school 查询：所有 schoolId 都返回有效学校
        com.volunteer.gaokao.entity.School school = new com.volunteer.gaokao.entity.School();
        school.setId(1L);
        school.setName("测试大学");
        when(schm.selectById(any())).thenReturn(school);
        return new RecommendationServiceImpl(gm, sm, schm);
    }

    @Test
    void 冲稳保分组正确() {
        // 用户位次 30000（直接传 rank）
        // 组1位次28600(稳区间), 组2位次30500(冲区间), 组3位次25000(稳), 组4位次10000(保)
        List<MajorGroup> groups = Arrays.asList(
                group(1L, 1L, "物理+化学", 28600),
                group(2L, 1L, "物理+化学", 30500),
                group(3L, 1L, "物理+化学", 25000),
                group(4L, 1L, "物理+化学", 10000)
        );
        RecommendationServiceImpl svc = buildService(groups, List.of());

        RecommendationRequest req = new RecommendationRequest();
        req.setProvince("四川");
        req.setSubjectType("物理");
        req.setElectives(List.of("化学"));
        req.setScore(600);
        req.setRank(30000);

        RecommendationResponse resp = svc.recommend(req);
        assertEquals(1, resp.getChong().size(), "应有一个冲刺");
        assertEquals(2, resp.getWen().size(), "应有两个稳妥");
        assertEquals(1, resp.getBao().size(), "应有一个保底");
        assertEquals("冲", resp.getChong().get(0).getStrategy());
        assertEquals(30000, resp.getUserRank());
    }

    @Test
    void 选科不匹配被过滤() {
        // 用户只选物理（无化学），物理+化学的组应被过滤
        List<MajorGroup> groups = Arrays.asList(
                group(1L, 1L, "物理+化学", 28600),
                group(2L, 1L, "物理", 30000)
        );
        RecommendationServiceImpl svc = buildService(groups, List.of());

        RecommendationRequest req = new RecommendationRequest();
        req.setProvince("四川");
        req.setSubjectType("物理");
        req.setElectives(List.of("地理"));  // 没选化学
        req.setScore(600);
        req.setRank(30000);

        RecommendationResponse resp = svc.recommend(req);
        // 只有"物理"要求的组2会被推荐
        int total = resp.getChong().size() + resp.getWen().size() + resp.getBao().size();
        assertEquals(1, total, "物理+化学要求的组应被过滤，只留物理组");
    }

    @Test
    void 位次通过一分一段推算() {
        ScoreSegment seg = new ScoreSegment();
        seg.setScore(600);
        seg.setCumRank(40500);
        List<ScoreSegment> segments = List.of(seg);

        List<MajorGroup> groups = List.of(group(1L, 1L, "物理", 40500));
        RecommendationServiceImpl svc = buildService(groups, segments);

        RecommendationRequest req = new RecommendationRequest();
        req.setProvince("四川");
        req.setSubjectType("物理");
        req.setScore(600);  // 不传 rank
        // 600 分 → 位次 40500，组1位次 40500 → 稳
        RecommendationResponse resp = svc.recommend(req);
        assertEquals(40500, resp.getUserRank(), "600分应推算出位次40500");
        assertEquals(1, resp.getWen().size(), "位次40500的组应为稳");
    }

    @Test
    void 无匹配时返回空但正常() {
        List<MajorGroup> groups = List.of(group(1L, 1L, "物理+化学", 1000));
        RecommendationServiceImpl svc = buildService(groups, List.of());

        RecommendationRequest req = new RecommendationRequest();
        req.setProvince("四川");
        req.setSubjectType("物理");
        req.setElectives(List.of("化学"));
        req.setScore(300);
        req.setRank(300000);  // 位次很后

        RecommendationResponse resp = svc.recommend(req);
        assertNotNull(resp);
        assertTrue(resp.getChong().isEmpty(), "位次太靠后不应有冲刺");
        assertTrue(resp.getWen().isEmpty(), "位次太靠后不应有稳妥");
        assertEquals(1, resp.getBao().size(), "位次远大于组位次(300000>1000*1.2)应为保底");
    }
}
