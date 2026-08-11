package com.volunteer.gaokao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.volunteer.gaokao.entity.MajorGroup;
import com.volunteer.gaokao.mapper.MajorGroupMapper;
import com.volunteer.gaokao.service.MajorGroupService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MajorGroupServiceImpl extends ServiceImpl<MajorGroupMapper, MajorGroup> implements MajorGroupService {
    @Override
    public List<MajorGroup> listBySchool(Long schoolId) {
        return list(new LambdaQueryWrapper<MajorGroup>()
                .eq(MajorGroup::getSchoolId, schoolId)
                .orderByAsc(MajorGroup::getGroupNo));
    }
}
