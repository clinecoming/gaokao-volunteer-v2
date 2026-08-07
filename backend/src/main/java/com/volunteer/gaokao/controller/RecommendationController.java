package com.volunteer.gaokao.controller;

import com.volunteer.gaokao.common.ApiResponse;
import com.volunteer.gaokao.dto.RecommendationRequest;
import com.volunteer.gaokao.service.RecommendationService;
import com.volunteer.gaokao.vo.RecommendationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "冲稳保推荐")
@RestController
@RequestMapping("/api/v1/recommendations")
@RequiredArgsConstructor
public class RecommendationController {
    private final RecommendationService recommendationService;

    @Operation(summary = "生成冲稳保推荐")
    @PostMapping
    public ApiResponse<RecommendationResponse> recommend(@Valid @RequestBody RecommendationRequest request) {
        return ApiResponse.ok(recommendationService.recommend(request));
    }
}
