package com.paulouchoa.notiflow.messaging;

import com.paulouchoa.notiflow.messaging.sender.ChannelSenderRegistry;
import com.paulouchoa.notiflow.notification.Notification;
import com.paulouchoa.notiflow.notification.NotificationRepository;
import com.paulouchoa.notiflow.notification.NotificationStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final NotificationRepository repository;
    private final ChannelSenderRegistry senders;

    @RabbitListener(queues = "notifications.EMAIL")
    public void onEmail(NotificationMessage message) {
        handle(message);
    }

    @RabbitListener(queues = "notifications.SMS")
    public void onSms(NotificationMessage message) {
        handle(message);
    }

    @RabbitListener(queues = "notifications.PUSH")
    public void onPush(NotificationMessage message) {
        handle(message);
    }

    @RabbitListener(queues = "notifications.dlq")
    public void onDeadLetter(NotificationMessage message) {
        repository.findByMessageId(message.messageId()).ifPresent(notification -> {
            notification.markDead("Exhausted delivery retries; moved to dead-letter queue");
            repository.save(notification);
            log.warn("Notification {} moved to dead-letter queue", notification.getMessageId());
        });
    }

    private void handle(NotificationMessage message) {
        Notification notification = repository.findByMessageId(message.messageId()).orElse(null);
        if (notification == null) {
            log.warn("Received unknown notification {}", message.messageId());
            return;
        }
        if (notification.getStatus() == NotificationStatus.SENT) {
            log.debug("Notification {} already delivered; skipping (idempotent)", message.messageId());
            return;
        }

        notification.incrementAttempts();
        try {
            senders.get(notification.getChannel()).send(notification);
            notification.markSent();
            repository.save(notification);
            log.info("Delivered notification {} via {}", notification.getMessageId(), notification.getChannel());
        } catch (RuntimeException ex) {
            notification.markFailed(ex.getMessage());
            repository.save(notification);
            throw ex;
        }
    }
}
