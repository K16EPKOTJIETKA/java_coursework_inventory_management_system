package com.example.coursework_danilov_v.repository;

import com.example.coursework_danilov_v.model.Notification;
import com.example.coursework_danilov_v.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserAndIsReadFalse(User user);
}
