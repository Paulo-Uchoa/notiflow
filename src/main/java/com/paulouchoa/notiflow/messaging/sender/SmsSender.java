package com.paulouchoa.notiflow.messaging.sender;

import com.paulouchoa.notiflow.notification.Channel;
import com.paulouchoa.notiflow.notification.Notification;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class SmsSender implements ChannelSender {

    @Override
    public Channel channel() {
        return Channel.SMS;
    }

    @Override
    public void send(Notification notification) {
        if (notification.getRecipient().contains("fail")) {
            throw new ChannelDeliveryException("Simulated SMS delivery failure for " + notification.getRecipient());
        }
        log.info("[SMS] to={} body='{}'", notification.getRecipient(), notification.getBody());
    }
}
