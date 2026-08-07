package com.volunteer.gaokao.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.gaokao.common.ApiResponse;
import com.volunteer.gaokao.common.PageResponse;
import com.volunteer.gaokao.entity.ScoreLine;
import com.volunteer.gaokao.service.ScoreLineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "历年分数线")
@RestController
@RequestMapping("/api/v1/scores")
@RequiredArgsConstructor
public class ScoreLineController {
    private final ScoreLineService scoreLineService;

    @Operation(summary = "分页查询分数线")
    @GetMapping
    public ApiResponse<PageResponse<ScoreLine>> search(
            @RequestParam(required = false) Long schoolId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String subjectType,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ScoreLine> result = scoreLineService.search(schoolId, year, province, subjectType, page, size);
        return ApiResponse.ok(new PageResponse<>(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords()));
    }
}
