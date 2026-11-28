package com.ecoclean.notification.controller;

import com.ecoclean.notification.dto.NotificationRequest;
import com.ecoclean.notification.dto.NotificationResponse;
import com.ecoclean.notification.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','DRIVER')")
    public ResponseEntity<List<NotificationResponse>> getAllNotifications(
            @RequestParam(value = "role", required = false) String role,
            @RequestParam(value = "type", required = false) String type) {
        return ResponseEntity.ok(notificationService.getAllNotifications(role, type));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DRIVER')")
    public ResponseEntity<NotificationResponse> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(notificationService.getById(id));
    }

    @PostMapping
    public ResponseEntity<NotificationResponse> createNotification(@Valid @RequestBody NotificationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(notificationService.createNotification(request));
    }

    @PutMapping("/{id}/read")
    @PreAuthorize("hasAnyRole('ADMIN','DRIVER')")
    public ResponseEntity<NotificationResponse> markAsRead(@PathVariable("id") Long id) {
        return ResponseEntity.ok(notificationService.markAsRead(id));
    }

    @PutMapping("/read-all")
    @PreAuthorize("hasAnyRole('ADMIN','DRIVER')")
    public ResponseEntity<Map<String, String>> markAllAsRead() {
        notificationService.markAllAsRead();
        return ResponseEntity.ok(Map.of("message", "All notifications marked as read"));
    }

    @DeleteMapping("/clear")
    @PreAuthorize("hasAnyRole('ADMIN','DRIVER')")
    public ResponseEntity<Map<String, String>> clearAll() {
        notificationService.clearAll();
        return ResponseEntity.ok(Map.of("message", "All notifications cleared"));
    }

    @GetMapping("/unread-count")
    @PreAuthorize("hasAnyRole('ADMIN','DRIVER')")
    public ResponseEntity<Map<String, Long>> getUnreadCount() {
        return ResponseEntity.ok(Map.of("unreadCount", notificationService.getUnreadCount()));
    }
}
