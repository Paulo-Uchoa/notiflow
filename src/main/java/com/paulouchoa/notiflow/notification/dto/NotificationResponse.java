package com.paulouchoa.notiflow.notification.dto;

import com.paulouchoa.notiflow.notification.Channel;
import com.paulouchoa.notiflow.notification.Notification;
import com.paulouchoa.notiflow.notification.NotificationStatus;
import java.time.Instant;

public record NotificationResponse(
        Long id,
        String messageId,
        Channel channel,
        String recipient,
        String subject,
        String body,
        NotificationStatus status,
        int attempts,
        String lastError,
        Instant createdAt,
        Instant updatedAt) {

    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getMessageId(),
                notification.getChannel(),
                notification.getRecipient(),
                notification.getSubject(),
                notification.getBody(),
                notification.getStatus(),
                notification.getAttempts(),
                notification.getLastError(),
                notification.getCreatedAt(),
                notification.getUpdatedAt());
    }
}
