package com.taoshanwenjing.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_site_config")
public class SiteConfig {

    @TableId
    private String configKey;

    private String configValue;
    private String remark;
    private LocalDateTime updatedAt;
}
