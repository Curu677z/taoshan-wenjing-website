package com.taoshanwenjing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_vessel")
public class Vessel {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String skuCode;
    private String name;
    private String category;
    private String shapeType;
    private Long clayId;
    private String capacity;
    private String craftDesc;
    private String authorName;
    private String teaPairing;
    private String summary;
    private String details;
    private String coverImage;
    private String pourVideoUrl;
    private String priceText;
    private Integer customizable;
    private Integer isFeatured;
    private Integer sortOrder;
    private Integer status;

    @TableLogic
    private Integer deleted;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
