package com.volunteer.gaokao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.volunteer.gaokao.entity.Major;
import com.volunteer.gaokao.mapper.MajorMapper;
import com.volunteer.gaokao.service.MajorService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class MajorServiceImpl extends ServiceImpl<MajorMapper, Major> implements MajorService {
    @Override
    public Page<Major> search(String name, String category, int page, int size) {
        LambdaQueryWrapper<Major> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(name), Major::getName, name)
               .eq(StringUtils.hasText(category), Major::getCategory, category)
               .orderByAsc(Major::getName);
        return page(new Page<>(page, size), wrapper);
    }
}
