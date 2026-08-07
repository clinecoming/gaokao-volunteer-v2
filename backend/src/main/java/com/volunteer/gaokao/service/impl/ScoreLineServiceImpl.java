package com.volunteer.gaokao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.volunteer.gaokao.entity.ScoreLine;
import com.volunteer.gaokao.mapper.ScoreLineMapper;
import com.volunteer.gaokao.service.ScoreLineService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ScoreLineServiceImpl extends ServiceImpl<ScoreLineMapper, ScoreLine> implements ScoreLineService {
    @Override
    public Page<ScoreLine> search(Long schoolId, Integer year, String province, String subjectType, int page, int size) {
        LambdaQueryWrapper<ScoreLine> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(schoolId != null, ScoreLine::getSchoolId, schoolId)
               .eq(year != null, ScoreLine::getYear, year)
               .eq(StringUtils.hasText(province), ScoreLine::getProvince, province)
               .eq(StringUtils.hasText(subjectType), ScoreLine::getSubjectType, subjectType)
               .orderByDesc(ScoreLine::getYear);
        return page(new Page<>(page, size), wrapper);
    }
}
