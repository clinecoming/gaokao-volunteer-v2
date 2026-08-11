package com.volunteer.gaokao.controller;

import com.volunteer.gaokao.common.ApiResponse;
import com.volunteer.gaokao.entity.MajorGroup;
import com.volunteer.gaokao.service.MajorGroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "院校专业组")
@RestController
@RequestMapping("/api/v1/schools/{schoolId}/groups")
@RequiredArgsConstructor
public class MajorGroupController {
    private final MajorGroupService majorGroupService;

    @Operation(summary = "查询某院校的专业组")
    @GetMapping
    public ApiResponse<List<MajorGroup>> listBySchool(@PathVariable Long schoolId) {
        return ApiResponse.ok(majorGroupService.listBySchool(schoolId));
    }
}
