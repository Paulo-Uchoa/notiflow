package com.paulouchoa.notiflow.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final MessagingProperties messaging;

    public void publish(NotificationMessage message) {
        rabbitTemplate.convertAndSend(
                messaging.exchange(),
                messaging.routingKeyFor(message.channel()),
                message);
    }
}
