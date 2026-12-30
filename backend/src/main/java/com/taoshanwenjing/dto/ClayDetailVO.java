package com.taoshanwenjing.dto;

import lombok.Data;

import java.util.List;

@Data
public class ClayDetailVO {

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
    private List<ClayTempVO> temps;

    @Data
    public static class ClayTempVO {
        private Long id;
        private String tempLabel;
        private String swatchColor;
        private String tileImage;
        private String firingDesc;
        private Integer sortOrder;
    }
}
