package com.taoshanwenjing.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class InquiryCreateRequest {

    @NotBlank(message = "咨询通道不能为空")
    private String channel;

    @NotBlank(message = "请填写您的称呼")
    private String customerName;

    @NotBlank(message = "请填写微信号或手机号")
    private String contactInfo;

    private String interest;
    private String preference;
    private String sourceRef;
    private String message;
}
