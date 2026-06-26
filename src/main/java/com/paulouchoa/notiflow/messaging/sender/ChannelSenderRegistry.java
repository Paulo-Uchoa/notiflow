package com.paulouchoa.notiflow.messaging.sender;

import com.paulouchoa.notiflow.notification.Channel;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ChannelSenderRegistry {

    private final Map<Channel, ChannelSender> senders = new EnumMap<>(Channel.class);

    public ChannelSenderRegistry(List<ChannelSender> channelSenders) {
        channelSenders.forEach(sender -> senders.put(sender.channel(), sender));
    }

    public ChannelSender get(Channel channel) {
        ChannelSender sender = senders.get(channel);
        if (sender == null) {
            throw new IllegalStateException("No sender registered for channel " + channel);
        }
        return sender;
    }
}
