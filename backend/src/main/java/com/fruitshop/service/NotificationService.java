package com.fruitshop.service;

import com.fruitshop.dto.NotificationResponse;
import com.fruitshop.model.Notification;
import com.fruitshop.model.NotificationType;
import com.fruitshop.repository.NotificationRepository;
import com.fruitshop.security.CurrentUserProvider;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final CurrentUserProvider currentUserProvider;

    public NotificationService(NotificationRepository notificationRepository,
                               CurrentUserProvider currentUserProvider) {
        this.notificationRepository = notificationRepository;
        this.currentUserProvider = currentUserProvider;
    }

    public void notify(Long userId, String title, String message, NotificationType type) {
        notificationRepository.save(new Notification(userId, title, message, type));
    }

    public List<NotificationResponse> myNotifications() {
        Long uid = currentUserProvider.getCurrentUser().getId();
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(uid)
                .stream().map(NotificationResponse::from).toList();
    }

    public long unreadCount() {
        Long uid = currentUserProvider.getCurrentUser().getId();
        return notificationRepository.countByUserIdAndReadFlagFalse(uid);
    }

    public void markRead(Long id) {
        notificationRepository.findById(id).ifPresent(n -> {
            n.setReadFlag(true);
            notificationRepository.save(n);
        });
    }

    public void markAllRead() {
        Long uid = currentUserProvider.getCurrentUser().getId();
        var list = notificationRepository.findByUserIdOrderByCreatedAtDesc(uid);
        list.forEach(n -> n.setReadFlag(true));
        notificationRepository.saveAll(list);
    }
}
