package com.wbt.taskmanager.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "taskmanager")
public record TaskManagerProperties(
    String apiVersion,
    Integer maxTasks,
    String defaultStatus
) {

}
