package com.taoshanwenjing.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VesselSaveRequest {

    private String skuCode;

    @NotBlank(message = "器物名称不能为空")
    private String name;

    @NotBlank(message = "所属分类不能为空")
    private String category;

    private String shapeType;
    private Long clayId;
    private String capacity;
    private String craftDesc;
    private String authorName;
    private String teaPairing;
    private String summary;
    private String details;

    @NotBlank(message = "请先上传器物主封面图")
    private String coverImage;

    private String pourVideoUrl;
    private String priceText;
    private Integer customizable;
    private Integer isFeatured;
    private Integer sortOrder;
    private Integer status;
}
