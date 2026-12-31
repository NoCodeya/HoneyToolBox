package com.honeytoolbox.properties;

import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** 上传策略配置，集中读取应用层需要复核的单文件大小上限。 */
@Validated
@ConfigurationProperties(prefix = "toolbox.upload")
public record ToolboxUploadProperties(@Positive long maxFileSizeBytes) {
}
