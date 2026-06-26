package com.paulouchoa.notiflow.messaging.sender;

import com.paulouchoa.notiflow.notification.Channel;
import com.paulouchoa.notiflow.notification.Notification;

public interface ChannelSender {

    Channel channel();

    void send(Notification notification);
}
