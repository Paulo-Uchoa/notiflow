package com.paulouchoa.notiflow.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.paulouchoa.notiflow.notification.dto.NotificationRequest;
import com.paulouchoa.notiflow.notification.dto.NotificationResponse;
import com.paulouchoa.notiflow.support.AbstractIntegrationTest;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class NotificationFlowIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private NotificationService service;

    @Autowired
    private NotificationRepository repository;

    @Test
    void successfulDelivery_marksNotificationAsSent() {
        NotificationResponse response = service.submit(
                new NotificationRequest(Channel.EMAIL, "user@example.com", "Welcome", "Hello there"));

        await().atMost(Duration.ofSeconds(15)).untilAsserted(() ->
                assertThat(statusOf(response)).isEqualTo(NotificationStatus.SENT));
    }

    @Test
    void failedDelivery_endsInDeadLetterAsDead() {
        NotificationResponse response = service.submit(
                new NotificationRequest(Channel.SMS, "fail@example.com", "Alert", "This will fail"));

        await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
                assertThat(statusOf(response)).isEqualTo(NotificationStatus.DEAD));

        Notification dead = repository.findByMessageId(response.messageId()).orElseThrow();
        assertThat(dead.getAttempts()).isGreaterThanOrEqualTo(1);
    }

    private NotificationStatus statusOf(NotificationResponse response) {
        return repository.findByMessageId(response.messageId()).orElseThrow().getStatus();
    }
}
