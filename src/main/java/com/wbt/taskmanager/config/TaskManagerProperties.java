package com.wbt.taskmanager.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@ConfigurationProperties(prefix = "taskmanager")
@Validated
public record TaskManagerProperties(
        @NotBlank String apiVersion,
        @Min(1) Integer maxTasks,
        @NotBlank String defaultStatus) {

}
