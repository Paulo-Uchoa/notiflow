package com.paulouchoa.notiflow.messaging;

import com.paulouchoa.notiflow.notification.Channel;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "notiflow.messaging")
public record MessagingProperties(
        String exchange,
        String deadLetterExchange,
        String deadLetterQueue) {

    public String queueFor(Channel channel) {
        return "notifications." + channel.name();
    }

    public String routingKeyFor(Channel channel) {
        return channel.name();
    }
}
