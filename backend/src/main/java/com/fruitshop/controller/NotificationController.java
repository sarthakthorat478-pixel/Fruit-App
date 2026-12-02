package com.fruitshop.controller;

import com.fruitshop.dto.MessageResponse;
import com.fruitshop.dto.NotificationResponse;
import com.fruitshop.service.NotificationService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<NotificationResponse> list() {
        return notificationService.myNotifications();
    }

    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount() {
        return Map.of("count", notificationService.unreadCount());
    }

    @PutMapping("/{id}/read")
    public MessageResponse markRead(@PathVariable Long id) {
        notificationService.markRead(id);
        return new MessageResponse("Marked as read");
    }

    @PutMapping("/read-all")
    public MessageResponse markAllRead() {
        notificationService.markAllRead();
        return new MessageResponse("All marked as read");
    }
}
