package com.paulouchoa.notiflow.messaging.sender;

import com.paulouchoa.notiflow.notification.Channel;
import com.paulouchoa.notiflow.notification.Notification;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class EmailSender implements ChannelSender {

    @Override
    public Channel channel() {
        return Channel.EMAIL;
    }

    @Override
    public void send(Notification notification) {
        if (notification.getRecipient().contains("fail")) {
            throw new ChannelDeliveryException("Simulated email delivery failure for " + notification.getRecipient());
        }
        log.info("[EMAIL] to={} subject='{}' body='{}'",
                notification.getRecipient(), notification.getSubject(), notification.getBody());
    }
}
