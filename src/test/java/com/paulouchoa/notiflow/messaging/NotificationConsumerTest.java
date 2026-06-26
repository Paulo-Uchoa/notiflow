package com.paulouchoa.notiflow.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.paulouchoa.notiflow.messaging.sender.ChannelDeliveryException;
import com.paulouchoa.notiflow.messaging.sender.ChannelSender;
import com.paulouchoa.notiflow.messaging.sender.ChannelSenderRegistry;
import com.paulouchoa.notiflow.notification.Channel;
import com.paulouchoa.notiflow.notification.Notification;
import com.paulouchoa.notiflow.notification.NotificationRepository;
import com.paulouchoa.notiflow.notification.NotificationStatus;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationConsumerTest {

    @Mock
    private NotificationRepository repository;
    @Mock
    private ChannelSenderRegistry senders;
    @Mock
    private ChannelSender sender;

    @InjectMocks
    private NotificationConsumer consumer;

    private NotificationMessage message(String id, Channel channel, String recipient) {
        return new NotificationMessage(id, channel, recipient, "subject", "body");
    }

    @Test
    void handle_marksSent_onSuccess() {
        Notification notification = new Notification("m1", Channel.EMAIL, "user@example.com", "subject", "body");
        when(repository.findByMessageId("m1")).thenReturn(Optional.of(notification));
        when(senders.get(Channel.EMAIL)).thenReturn(sender);
        when(repository.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        consumer.onEmail(message("m1", Channel.EMAIL, "user@example.com"));

        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.SENT);
        assertThat(notification.getAttempts()).isEqualTo(1);
        verify(sender).send(notification);
    }

    @Test
    void handle_marksFailedAndRethrows_onSenderError() {
        Notification notification = new Notification("m2", Channel.EMAIL, "fail@example.com", "subject", "body");
        when(repository.findByMessageId("m2")).thenReturn(Optional.of(notification));
        when(senders.get(Channel.EMAIL)).thenReturn(sender);
        doThrow(new ChannelDeliveryException("boom")).when(sender).send(notification);
        when(repository.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertThatThrownBy(() -> consumer.onEmail(message("m2", Channel.EMAIL, "fail@example.com")))
                .isInstanceOf(ChannelDeliveryException.class);

        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.FAILED);
        assertThat(notification.getLastError()).contains("boom");
    }

    @Test
    void handle_skips_whenAlreadySent() {
        Notification notification = new Notification("m3", Channel.EMAIL, "user@example.com", "subject", "body");
        notification.markSent();
        when(repository.findByMessageId("m3")).thenReturn(Optional.of(notification));

        consumer.onEmail(message("m3", Channel.EMAIL, "user@example.com"));

        verifyNoInteractions(senders);
        verify(repository, never()).save(any());
    }

    @Test
    void deadLetter_marksDead() {
        Notification notification = new Notification("m4", Channel.PUSH, "fail@example.com", "subject", "body");
        notification.markFailed("boom");
        when(repository.findByMessageId("m4")).thenReturn(Optional.of(notification));
        when(repository.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        consumer.onDeadLetter(message("m4", Channel.PUSH, "fail@example.com"));

        assertThat(notification.getStatus()).isEqualTo(NotificationStatus.DEAD);
    }
}
