package com.example.cafeordersystem.service;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.cafeordersystem.entity.Order;
import com.example.cafeordersystem.entity.OrderItem;
import com.example.cafeordersystem.entity.Product;
import com.example.cafeordersystem.entity.User;
import com.example.cafeordersystem.form.OrderForm;
import com.example.cafeordersystem.model.Cart;
import com.example.cafeordersystem.model.CartItem;
import com.example.cafeordersystem.repository.OrderItemRepository;
import com.example.cafeordersystem.repository.OrderRepository;
import com.example.cafeordersystem.repository.ProductRepository;
import com.example.cafeordersystem.repository.UserRepository;
@Service
public class OrderService {
	private final OrderRepository orderRepository;
	private final OrderItemRepository orderItemRepository;
	private final ProductRepository productRepository;
	private final UserRepository userRepository;
	public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
			ProductRepository productRepository, UserRepository userRepository) {
		this.orderRepository = orderRepository;
		this.orderItemRepository = orderItemRepository;
		this.productRepository = productRepository;
		this.userRepository = userRepository;
	}
	@Transactional
	public Order placeOrder(OrderForm form, Cart cart, String username, String requestToken) {
		if (form == null || cart == null) {
			throw new IllegalStateException("注文情報が不足しています。");
		}
		if (requestToken == null || requestToken.isBlank()) {
			throw new IllegalStateException("注文リクエストが無効です。");
		}
		List<CartItem> cartItems = cart.getItems();
		if (cartItems.isEmpty()) {
			throw new IllegalStateException("カートが空です。");
		}
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> new IllegalStateException("ログインユーザーが見つかりません。"));
		List<OrderItem> orderItems = new ArrayList<>();
		BigDecimal totalAmount = BigDecimal.ZERO;
		for (CartItem cartItem : cartItems) {
			Product product = productRepository.findById(cartItem.getProductId())
					.orElseThrow(() -> new IllegalStateException("商品が見つかりません。"));
			if (!product.isActive()) {
				throw new IllegalStateException("販売停止の商品が含まれています。");
			}
			if (cartItem.getQuantity() < 1 || cartItem.getQuantity() > 99) {
				throw new IllegalStateException("商品の数量が不正です。");
			}
			if (product.getPrice().compareTo(cartItem.getUnitPrice()) != 0) {
				throw new IllegalStateException("商品価格が変更されました。カートを作り直してください。");
			}
			OrderItem orderItem = new OrderItem(null, product.getId(), product.getName(), product.getPrice(), cartItem.getQuantity());
			orderItems.add(orderItem);
			totalAmount = totalAmount.add(orderItem.getSubtotal());
		}
		Order order = new Order(user.getId(), form.getCustomerName(), form.getEmail(), form.getPhoneNumber(), totalAmount, requestToken);
		Order savedOrder = orderRepository.saveAndFlush(order);
		List<OrderItem> savedItems = new ArrayList<>();
		for (OrderItem item : orderItems) {
			savedItems.add(new OrderItem(savedOrder.getId(), item.getProductId(), item.getProductName(), item.getUnitPrice(), item.getQuantity()));
		}
		orderItemRepository.saveAll(savedItems);
		orderItemRepository.flush();
		return savedOrder;
	}
	@Transactional(readOnly = true)
	public Order getOrderForCustomer(Long orderId, String username) {
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> new IllegalStateException("ユーザーが見つかりません。"));
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new IllegalStateException("注文が見つかりません。"));
		if (!order.getUserId().equals(user.getId())) {
			throw new IllegalStateException("この注文を表示する権限がありません。");
		}
		return order;
	}
	@Transactional(readOnly = true)
	public Order findOwnedOrderByToken(String requestToken, String username) {
		Order order = orderRepository.findByRequestToken(requestToken).orElse(null);
		if (order == null) {
			return null;
		}
		User user = userRepository.findByUsername(username).orElse(null);
		if (user == null || !order.getUserId().equals(user.getId())) {
			return null;
		}
		return order;
	}
	@Transactional(readOnly = true)
	public List<OrderItem> getOrderItems(Long orderId) {
		return orderItemRepository.findByOrderIdOrderByIdAsc(orderId);
	}
}
