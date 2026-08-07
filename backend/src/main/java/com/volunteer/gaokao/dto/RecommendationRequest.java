package com.volunteer.gaokao.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class RecommendationRequest {
    @NotBlank(message = "省份必填")
    private String province;
    @NotBlank(message = "首选科目必填(物理/历史)")
    private String subjectType;
    @NotNull(message = "分数必填")
    @Min(0) @Max(750)
    private Integer score;
    /** 再选科目组合，如 ["化学","生物"] */
    private List<String> electives;
    /** 用户位次（不填则按一分一段表推算） */
    private Integer rank;
    /** 专业偏好关键词 */
    private List<String> preferredMajors;
    /** 地域偏好 */
    private List<String> preferredRegions;
}
