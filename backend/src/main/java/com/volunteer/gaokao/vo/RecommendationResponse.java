package com.volunteer.gaokao.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class RecommendationResponse {
    private Integer userScore;
    private Integer userRank;
    private List<RecommendationItemVO> chong; // 冲
    private List<RecommendationItemVO> wen;   // 稳
    private List<RecommendationItemVO> bao;   // 保
    private String strategyDescription;
}
