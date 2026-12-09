package com.example.cafeordersystem.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.cafeordersystem.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
	Optional<Order> findByRequestToken(String requestToken);

	Page<Order> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);
}