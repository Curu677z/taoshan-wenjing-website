package com.taoshanwenjing.dto;

import lombok.Data;

@Data
public class VesselVO {

    private Long id;
    private String skuCode;
    private String name;
    private String category;
    private String categoryLabel;
    private String shapeType;
    private Long clayId;
    private String clayKey;
    private String clayName;
    private String claySwatchColor;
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
}
