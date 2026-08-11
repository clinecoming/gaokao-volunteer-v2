package com.volunteer.gaokao.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.volunteer.gaokao.entity.MajorGroup;

import java.util.List;

public interface MajorGroupService extends IService<MajorGroup> {
    List<MajorGroup> listBySchool(Long schoolId);
}
