package com.paulouchoa.notiflow.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.paulouchoa.notiflow.common.BusinessException;
import com.paulouchoa.notiflow.common.NotFoundException;
import com.paulouchoa.notiflow.messaging.NotificationMessage;
import com.paulouchoa.notiflow.messaging.NotificationPublisher;
import com.paulouchoa.notiflow.notification.dto.NotificationRequest;
import com.paulouchoa.notiflow.notification.dto.NotificationResponse;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository repository;
    @Mock
    private NotificationPublisher publisher;

    @InjectMocks
    private NotificationService service;

    @Test
    void submit_persistsPendingAndPublishes() {
        when(repository.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        NotificationResponse response = service.submit(
                new NotificationRequest(Channel.EMAIL, "user@example.com", "Welcome", "Hello"));

        assertThat(response.status()).isEqualTo(NotificationStatus.PENDING);
        assertThat(response.channel()).isEqualTo(Channel.EMAIL);
        assertThat(response.messageId()).isNotBlank();
        verify(repository).save(any(Notification.class));
        verify(publisher).publish(any(NotificationMessage.class));
    }

    @Test
    void retry_throwsBusinessException_whenAlreadySent() {
        Notification notification = new Notification("m1", Channel.EMAIL, "user@example.com", "s", "b");
        notification.markSent();
        when(repository.findById(1L)).thenReturn(Optional.of(notification));

        assertThatThrownBy(() -> service.retry(1L)).isInstanceOf(BusinessException.class);
        verify(publisher, never()).publish(any());
    }

    @Test
    void retry_republishes_whenFailed() {
        Notification notification = new Notification("m2", Channel.SMS, "user@example.com", "s", "b");
        notification.markFailed("boom");
        when(repository.findById(1L)).thenReturn(Optional.of(notification));

        NotificationResponse response = service.retry(1L);

        verify(publisher).publish(any(NotificationMessage.class));
        assertThat(response.messageId()).isEqualTo("m2");
    }

    @Test
    void get_throwsNotFound_whenMissing() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(9L)).isInstanceOf(NotFoundException.class);
    }
}
