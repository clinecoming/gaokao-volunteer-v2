package com.volunteer.gaokao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("score_line")
public class ScoreLine {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long schoolId;
    private Long majorId;
    private Integer year;
    private String province;
    private String subjectType;
    private String batch;
    private Integer minScore;
    private Integer minRank;
    private Integer avgScore;
    private Integer controlLine;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
