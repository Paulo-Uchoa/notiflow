package com.paulouchoa.notiflow.notification.dto;

import com.paulouchoa.notiflow.notification.Channel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NotificationRequest(
        @NotNull Channel channel,
        @NotBlank @Size(max = 255) String recipient,
        @Size(max = 255) String subject,
        @NotBlank String body) {
}
