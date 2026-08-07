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
    @NotBlank(message = "科类必填")
    private String subjectType;
    @NotNull(message = "分数必填")
    @Min(0) @Max(750)
    private Integer score;
    private Integer rank;
    private List<String> preferredRegions;
    private List<String> preferredMajors;
}
