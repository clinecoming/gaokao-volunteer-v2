package com.volunteer.gaokao.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RecommendationItemVO {
    private Long schoolId;
    private String schoolName;
    private Long majorId;
    private String majorName;
    private Integer latestMinScore;
    private Integer scoreGap;
    private String strategy; // 冲/稳/保
    private String reason;
}
