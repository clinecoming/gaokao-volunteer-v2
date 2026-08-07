package com.volunteer.gaokao.service;

import com.volunteer.gaokao.dto.RecommendationRequest;
import com.volunteer.gaokao.vo.RecommendationResponse;

public interface RecommendationService {
    RecommendationResponse recommend(RecommendationRequest request);
}
