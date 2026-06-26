package com.paulouchoa.notiflow.notification;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Optional<Notification> findByMessageId(String messageId);

    boolean existsByMessageIdAndStatus(String messageId, NotificationStatus status);

    Page<Notification> findByStatus(NotificationStatus status, Pageable pageable);

    Page<Notification> findByChannel(Channel channel, Pageable pageable);

    Page<Notification> findByChannelAndStatus(Channel channel, NotificationStatus status, Pageable pageable);
}
