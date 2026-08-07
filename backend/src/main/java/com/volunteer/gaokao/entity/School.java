package com.volunteer.gaokao.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("school")
public class School {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String province;
    private String city;
    private String level;
    private String type;
    @TableField("is_985")
    private Boolean is985;
    @TableField("is_211")
    private Boolean is211;
    @TableField("is_shuangyiliu")
    private Boolean isShuangyiliu;
    private String introduction;
    private String coverUrl;
    private String officialUrl;
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
