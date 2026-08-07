package com.volunteer.gaokao.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.gaokao.common.ApiResponse;
import com.volunteer.gaokao.common.PageResponse;
import com.volunteer.gaokao.entity.Major;
import com.volunteer.gaokao.service.MajorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "专业查询")
@RestController
@RequestMapping("/api/v1/majors")
@RequiredArgsConstructor
public class MajorController {
    private final MajorService majorService;

    @Operation(summary = "分页查询专业")
    @GetMapping
    public ApiResponse<PageResponse<Major>> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Major> result = majorService.search(name, category, page, size);
        return ApiResponse.ok(new PageResponse<>(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords()));
    }
}
