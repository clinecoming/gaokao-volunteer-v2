package com.volunteer.gaokao.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.volunteer.gaokao.entity.ScoreLine;

public interface ScoreLineService extends IService<ScoreLine> {
    Page<ScoreLine> search(Long schoolId, Integer year, String province, String subjectType, int page, int size);
}
