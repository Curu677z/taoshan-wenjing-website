package com.taoshanwenjing.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class InquiryFollowRequest {

    @NotBlank(message = "跟进状态不能为空")
    private String followStatus;

    private String adminRemark;
}
