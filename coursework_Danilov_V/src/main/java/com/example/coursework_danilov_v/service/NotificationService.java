package com.example.coursework_danilov_v.service;


import com.example.coursework_danilov_v.dto.notification.NotificationResponse;
import com.example.coursework_danilov_v.mapper.NotificationMapper;
import com.example.coursework_danilov_v.model.Notification;
import com.example.coursework_danilov_v.model.User;
import com.example.coursework_danilov_v.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final SecurityService securityService;

    @Transactional
    public NotificationResponse createNotification(String message, User manager) {


        Notification notification = new Notification();
        notification.setUser(manager);
        notification.setMessage(message);
        notification.setRead(false);
        Notification saved = notificationRepository.save(notification);

        return NotificationMapper.toResponse(saved);
    }

    public List<NotificationResponse> getUnreadForCurrentUser() {

        User user = securityService.getCurrentUser();

        return notificationRepository.findByUserAndIsReadFalse(user)
                .stream()
                .map(NotificationMapper::toResponse)
                .toList();
    }

    @Transactional
    public void markAsRead(Long id) {

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        notification.setRead(true);

        notificationRepository.save(notification);
    }

    @Transactional
    public void markAsReadAll() {
        User currentUser = securityService.getCurrentUser();

        List<Notification> unreadNotifications = notificationRepository.findByUserAndIsReadFalse(currentUser);

        unreadNotifications.forEach(notification -> notification.setRead(true));

        notificationRepository.saveAll(unreadNotifications);
    }
}
