package com.paulouchoa.notiflow.messaging.sender;

import com.paulouchoa.notiflow.notification.Channel;
import com.paulouchoa.notiflow.notification.Notification;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PushSender implements ChannelSender {

    @Override
    public Channel channel() {
        return Channel.PUSH;
    }

    @Override
    public void send(Notification notification) {
        if (notification.getRecipient().contains("fail")) {
            throw new ChannelDeliveryException("Simulated push delivery failure for " + notification.getRecipient());
        }
        log.info("[PUSH] to={} title='{}' body='{}'",
                notification.getRecipient(), notification.getSubject(), notification.getBody());
    }
}
