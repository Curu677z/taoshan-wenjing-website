package com.taoshanwenjing.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class ClaySaveRequest {

    @NotBlank(message = "泥料唯一标识不能为空")
    private String clayKey;

    @NotBlank(message = "样本编号不能为空")
    private String code;

    @NotBlank(message = "泥料名称不能为空")
    private String name;

    @NotBlank(message = "泥料大系不能为空")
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

    private List<ClayTempItem> temps;

    @Data
    public static class ClayTempItem {
        @NotBlank(message = "窑温标签不能为空")
        private String tempLabel;
        @NotBlank(message = "试片色值不能为空")
        private String swatchColor;
        private String tileImage;
        @NotBlank(message = "发色说明不能为空")
        private String firingDesc;
        private Integer sortOrder;
    }
}
