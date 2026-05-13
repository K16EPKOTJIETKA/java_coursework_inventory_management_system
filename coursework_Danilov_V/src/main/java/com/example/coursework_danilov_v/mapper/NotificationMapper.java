package com.example.coursework_danilov_v.mapper;

import com.example.coursework_danilov_v.dto.notification.NotificationResponse;
import com.example.coursework_danilov_v.model.Notification;

public class NotificationMapper {

    public static NotificationResponse toResponse(Notification notification) {
        if (notification == null) return null;

        NotificationResponse dto = new NotificationResponse();
        dto.setId(notification.getId());
        dto.setMessage(notification.getMessage());
        dto.setRead(notification.isRead());

        if (notification.getUser() != null) {
            dto.setUsername(notification.getUser().getUsername());
        }

        return dto;
    }


}
