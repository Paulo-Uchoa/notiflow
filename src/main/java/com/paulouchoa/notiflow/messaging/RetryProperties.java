package com.paulouchoa.notiflow.messaging;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "notiflow.retry")
public record RetryProperties(int maxAttempts) {
}
