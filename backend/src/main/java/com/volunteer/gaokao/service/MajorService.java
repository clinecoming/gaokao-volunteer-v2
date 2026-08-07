package com.volunteer.gaokao.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.volunteer.gaokao.entity.Major;

public interface MajorService extends IService<Major> {
    Page<Major> search(String name, String category, int page, int size);
}
