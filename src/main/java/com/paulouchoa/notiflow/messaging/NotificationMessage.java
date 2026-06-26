package com.paulouchoa.notiflow.messaging;

import com.paulouchoa.notiflow.notification.Channel;

public record NotificationMessage(
        String messageId,
        Channel channel,
        String recipient,
        String subject,
        String body) {
}
