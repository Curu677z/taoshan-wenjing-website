package com.taoshanwenjing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_clay")
public class Clay {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String clayKey;
    private String code;
    private String name;
    private String series;
    private String tagline;
    private String originNote;
    private String meshSpec;
    private String agingPeriod;
    private String shrinkageRate;
    private String teaPairing;
    private String swatchColor;
    private String coverImage;
    private Integer sampleAvailable;
    private String minOrderNote;
    private Integer sortOrder;
    private Integer status;

    @TableLogic
    private Integer deleted;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
