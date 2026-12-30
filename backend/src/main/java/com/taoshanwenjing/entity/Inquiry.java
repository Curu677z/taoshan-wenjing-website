package com.taoshanwenjing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_inquiry")
public class Inquiry {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String channel;
    private String targetEntity;
    private String customerName;
    private String contactInfo;
    private String interest;
    private String preference;
    private String sourceRef;
    private String message;
    private String followStatus;
    private String adminRemark;
    private String clientIp;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
