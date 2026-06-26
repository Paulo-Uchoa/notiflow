package com.paulouchoa.notiflow.notification;

import com.paulouchoa.notiflow.common.BusinessException;
import com.paulouchoa.notiflow.common.NotFoundException;
import com.paulouchoa.notiflow.common.PageResponse;
import com.paulouchoa.notiflow.messaging.NotificationMessage;
import com.paulouchoa.notiflow.messaging.NotificationPublisher;
import com.paulouchoa.notiflow.notification.dto.NotificationRequest;
import com.paulouchoa.notiflow.notification.dto.NotificationResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repository;
    private final NotificationPublisher publisher;

    public NotificationResponse submit(NotificationRequest request) {
        String messageId = UUID.randomUUID().toString();
        Notification notification = new Notification(messageId, request.channel(),
                request.recipient(), request.subject(), request.body());
        repository.save(notification);
        publisher.publish(toMessage(notification));
        return NotificationResponse.from(notification);
    }

    @Transactional(readOnly = true)
    public NotificationResponse get(Long id) {
        return NotificationResponse.from(require(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> list(Channel channel, NotificationStatus status, Pageable pageable) {
        Page<Notification> page;
        if (channel != null && status != null) {
            page = repository.findByChannelAndStatus(channel, status, pageable);
        } else if (channel != null) {
            page = repository.findByChannel(channel, pageable);
        } else if (status != null) {
            page = repository.findByStatus(status, pageable);
        } else {
            page = repository.findAll(pageable);
        }
        return PageResponse.of(page, NotificationResponse::from);
    }

    public NotificationResponse retry(Long id) {
        Notification notification = require(id);
        if (notification.getStatus() == NotificationStatus.SENT) {
            throw new BusinessException("Notification was already delivered");
        }
        publisher.publish(toMessage(notification));
        return NotificationResponse.from(notification);
    }

    private NotificationMessage toMessage(Notification notification) {
        return new NotificationMessage(
                notification.getMessageId(),
                notification.getChannel(),
                notification.getRecipient(),
                notification.getSubject(),
                notification.getBody());
    }

    private Notification require(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Notification not found: " + id));
    }
}
