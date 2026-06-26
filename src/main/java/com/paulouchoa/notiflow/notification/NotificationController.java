package com.paulouchoa.notiflow.notification;

import com.paulouchoa.notiflow.common.PageResponse;
import com.paulouchoa.notiflow.notification.dto.NotificationRequest;
import com.paulouchoa.notiflow.notification.dto.NotificationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Submit and track asynchronous notifications")
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping
    @Operation(summary = "Submit a notification for asynchronous delivery")
    public ResponseEntity<NotificationResponse> submit(@Valid @RequestBody NotificationRequest request) {
        NotificationResponse created = notificationService.submit(request);
        return ResponseEntity.created(URI.create("/api/notifications/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a notification and its delivery status")
    public NotificationResponse get(@PathVariable Long id) {
        return notificationService.get(id);
    }

    @GetMapping
    @Operation(summary = "List notifications, optionally filtered by channel and status")
    public PageResponse<NotificationResponse> list(
            @RequestParam(required = false) Channel channel,
            @RequestParam(required = false) NotificationStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return notificationService.list(channel, status, pageable);
    }

    @PostMapping("/{id}/retry")
    @Operation(summary = "Re-publish a failed or dead-lettered notification for another delivery attempt")
    public NotificationResponse retry(@PathVariable Long id) {
        return notificationService.retry(id);
    }
}
