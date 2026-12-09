package com.example.cafeordersystem.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.cafeordersystem.entity.Order;
import com.example.cafeordersystem.entity.OrderItem;
import com.example.cafeordersystem.repository.OrderItemRepository;
import com.example.cafeordersystem.repository.OrderRepository;

@Service
@Transactional(readOnly = true)
public class AdminOrderService {
	private static final int PAGE_SIZE = 10;
	private final OrderRepository orderRepository;
	private final OrderItemRepository orderItemRepository;

	public AdminOrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository) {
		this.orderRepository = orderRepository;
		this.orderItemRepository = orderItemRepository;
	}

	public Page<Order> getOrders(int page) {
		int safePage = Math.max(page, 0);
		PageRequest pageable = PageRequest.of(safePage, PAGE_SIZE);
		Page<Order> result = orderRepository.findAllByOrderByCreatedAtDescIdDesc(pageable);
		if (result.getTotalElements() == 0) {
			return result;
		}
		if (safePage >= result.getTotalPages()) {
			int lastPage = result.getTotalPages() - 1;
			return orderRepository.findAllByOrderByCreatedAtDescIdDesc(PageRequest.of(lastPage, PAGE_SIZE));
		}
		return result;
	}

	public Order getOrderById(Long orderId) {
		if (orderId == null || orderId <= 0) {
			throw new IllegalArgumentException("注文IDが正しくありません。");
		}
		return orderRepository.findById(orderId).orElseThrow(() -> new IllegalArgumentException("指定された注文が見つかりません。"));
	}

	public List<OrderItem> getOrderItems(Long orderId) {
		return orderItemRepository.findByOrderIdOrderByIdAsc(orderId);
	}

	public BigDecimal calculateItemsTotal(List<OrderItem> items) {
		BigDecimal total = BigDecimal.ZERO;
		for (OrderItem item : items) {
			total = total.add(item.getSubtotal());
		}
		return total;
	}

	public boolean isTotalConsistent(Order order, BigDecimal itemsTotal) {
		if (order == null || itemsTotal == null) {
			return false;
		}
		return order.getOrderTotal().compareTo(itemsTotal) == 0;
	}
}