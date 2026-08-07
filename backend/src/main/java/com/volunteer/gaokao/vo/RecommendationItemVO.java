package com.volunteer.gaokao.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RecommendationItemVO {
    private Long schoolId;
    private String schoolName;
    private Long groupId;
    private String groupNo;
    private String groupName;
    private String subjectReq;
    private Integer planCount;
    private Integer minScore;
    private Integer minRank;
    private Integer rankGap;    // 位次差：用户位次 - 组最低位次（负=够得着）
    private String strategy;    // 冲/稳/保
    private String reason;
}
