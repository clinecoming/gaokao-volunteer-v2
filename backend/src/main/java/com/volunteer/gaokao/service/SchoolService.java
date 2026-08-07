package com.volunteer.gaokao.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.volunteer.gaokao.entity.School;

public interface SchoolService extends IService<School> {
    Page<School> search(String name, String province, String level, String type,
                        Boolean is985, Boolean is211, int page, int size);
}
