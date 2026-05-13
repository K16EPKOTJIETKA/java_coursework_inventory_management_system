package com.example.coursework_danilov_v.service;

import com.example.coursework_danilov_v.dto.notification.NotificationResponse;
import com.example.coursework_danilov_v.model.Notification;
import com.example.coursework_danilov_v.model.User;
import com.example.coursework_danilov_v.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceTest {
    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private SecurityService securityService;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void createNotification_success() {

        User user = new User();
        user.setId(1L);

        Notification saved = new Notification();
        saved.setUser(user);
        saved.setMessage("Hello");
        saved.setRead(false);

        when(notificationRepository.save(any(Notification.class)))
                .thenReturn(saved);

        NotificationResponse response =
                notificationService.createNotification("Hello", user);

        assertNotNull(response);
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    void getUnreadForCurrentUser_success() {

        User user = new User();
        user.setId(1L);

        Notification n1 = new Notification();
        n1.setUser(user);
        n1.setRead(false);
        n1.setMessage("msg1");

        Notification n2 = new Notification();
        n2.setUser(user);
        n2.setRead(false);
        n2.setMessage("msg2");

        when(securityService.getCurrentUser())
                .thenReturn(user);

        when(notificationRepository.findByUserAndIsReadFalse(user))
                .thenReturn(List.of(n1, n2));

        List<NotificationResponse> result =
                notificationService.getUnreadForCurrentUser();

        assertEquals(2, result.size());
    }

    @Test
    void markAsRead_success() {

        Notification notification = new Notification();
        notification.setId(1L);
        notification.setRead(false);

        when(notificationRepository.findById(1L))
                .thenReturn(Optional.of(notification));

        notificationService.markAsRead(1L);

        assertTrue(notification.isRead());
        verify(notificationRepository).save(notification);
    }

    @Test
    void markAsRead_shouldThrow_whenNotFound() {

        when(notificationRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> notificationService.markAsRead(1L));

        assertEquals("Notification not found", ex.getMessage());
    }

    @Test
    void markAsRead_alreadyRead() {
        Notification notification = new Notification();
        notification.setRead(true);

        when(notificationRepository.findById(1L))
                .thenReturn(Optional.of(notification));

        notificationService.markAsRead(1L);

        verify(notificationRepository).save(notification);
    }
}
