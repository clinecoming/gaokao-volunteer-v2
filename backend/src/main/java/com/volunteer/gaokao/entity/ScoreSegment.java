package com.volunteer.gaokao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("score_segment")
public class ScoreSegment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer year;
    private String province;
    private String subjectType;
    private Integer score;
    private Integer cumRank;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
