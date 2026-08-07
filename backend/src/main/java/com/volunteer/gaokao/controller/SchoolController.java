package com.volunteer.gaokao.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.volunteer.gaokao.common.ApiResponse;
import com.volunteer.gaokao.common.PageResponse;
import com.volunteer.gaokao.entity.School;
import com.volunteer.gaokao.service.SchoolService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "学校查询")
@RestController
@RequestMapping("/api/v1/schools")
@RequiredArgsConstructor
public class SchoolController {

    private final SchoolService schoolService;

    @Operation(summary = "分页查询学校")
    @GetMapping
    public ApiResponse<PageResponse<School>> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Boolean is985,
            @RequestParam(required = false) Boolean is211,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<School> result = schoolService.search(name, province, level, type, is985, is211, page, size);
        PageResponse<School> resp = new PageResponse<>(
                result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
        return ApiResponse.ok(resp);
    }

    @Operation(summary = "获取学校详情")
    @GetMapping("/{id}")
    public ApiResponse<School> detail(@PathVariable Long id) {
        return ApiResponse.ok(schoolService.getById(id));
    }
}
