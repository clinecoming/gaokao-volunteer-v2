package com.volunteer.gaokao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.volunteer.gaokao.entity.School;
import com.volunteer.gaokao.mapper.SchoolMapper;
import com.volunteer.gaokao.service.SchoolService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class SchoolServiceImpl extends ServiceImpl<SchoolMapper, School> implements SchoolService {

    @Override
    public Page<School> search(String name, String province, String level, String type,
                               Boolean is985, Boolean is211, int page, int size) {
        LambdaQueryWrapper<School> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(name), School::getName, name)
               .eq(StringUtils.hasText(province), School::getProvince, province)
               .eq(StringUtils.hasText(level), School::getLevel, level)
               .eq(StringUtils.hasText(type), School::getType, type)
               .eq(is985 != null, School::getIs985, is985)
               .eq(is211 != null, School::getIs211, is211)
               .orderByDesc(School::getIs985)
               .orderByDesc(School::getIs211)
               .orderByAsc(School::getName);
        return page(new Page<>(page, size), wrapper);
    }
}
