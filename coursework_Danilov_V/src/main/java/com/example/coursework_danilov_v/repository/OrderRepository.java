package com.example.coursework_danilov_v.repository;

import com.example.coursework_danilov_v.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
