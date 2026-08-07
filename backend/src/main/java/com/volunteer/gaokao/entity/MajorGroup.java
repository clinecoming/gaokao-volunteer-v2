package com.volunteer.gaokao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("major_group")
public class MajorGroup {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long schoolId;
    private String groupNo;
    private String name;
    private String subjectReq;
    private Integer planCount;
    private Integer minScore;
    private Integer minRank;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
