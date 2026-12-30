package com.taoshanwenjing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_clay_temp")
public class ClayTemp {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long clayId;
    private String tempLabel;
    private String swatchColor;
    private String tileImage;
    private String firingDesc;
    private Integer sortOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
