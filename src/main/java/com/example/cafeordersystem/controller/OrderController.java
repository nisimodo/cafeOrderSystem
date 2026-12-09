package com.example.cafeordersystem.controller;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.cafeordersystem.entity.Order;
import com.example.cafeordersystem.entity.OrderItem;
import com.example.cafeordersystem.form.OrderForm;
import com.example.cafeordersystem.model.Cart;
import com.example.cafeordersystem.service.CartService;
import com.example.cafeordersystem.service.OrderPreparationService;
import com.example.cafeordersystem.service.OrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
@Controller
public class OrderController {
	private static final String CHECKOUT_TOKEN_KEY = "checkoutToken";
	private static final String LAST_ORDER_ID_KEY = "lastOrderId";
	private static final String LAST_ORDER_TOKEN_KEY = "lastOrderToken";
	private final CartService cartService;
	private final OrderPreparationService orderPreparationService;
	private final OrderService orderService;
	private final Validator validator;
	public OrderController(CartService cartService, OrderPreparationService orderPreparationService,
			OrderService orderService, Validator validator) {
		this.cartService = cartService;
		this.orderPreparationService = orderPreparationService;
		this.orderService = orderService;
		this.validator = validator;
	}
	@GetMapping("/customer/order")
	public String showOrderForm(HttpSession session, Model model) {
		if (!orderPreparationService.hasCartItems(session)) {
			return "redirect:/customer/cart";
		}
		OrderForm draft = orderPreparationService.getDraft(session);
		model.addAttribute("orderForm", draft != null ? draft : new OrderForm());
		addCartAttributes(model, session);
		return "customer/order_form";
	}
	@PostMapping("/customer/order/confirm")
	public String validateOrder(@Valid @ModelAttribute("orderForm") OrderForm orderForm, BindingResult bindingResult,
			HttpSession session, Model model) {
		if (!orderPreparationService.hasCartItems(session)) {
			return "redirect:/customer/cart";
		}
		if (bindingResult.hasErrors()) {
			addCartAttributes(model, session);
			return "customer/order_form";
		}
		orderPreparationService.saveDraft(orderForm, session);
		session.removeAttribute(CHECKOUT_TOKEN_KEY);
		return "redirect:/customer/order/confirm";
	}
	@GetMapping("/customer/order/confirm")
	public String showOrderConfirmation(HttpSession session, Model model) {
		if (!orderPreparationService.hasCartItems(session)) {
			return "redirect:/customer/cart";
		}
		OrderForm draft = orderPreparationService.getDraft(session);
		if (draft == null) {
			return "redirect:/customer/order";
		}
		Object token = session.getAttribute(CHECKOUT_TOKEN_KEY);
		if (!(token instanceof String)) {
			token = UUID.randomUUID().toString();
			session.setAttribute(CHECKOUT_TOKEN_KEY, token);
		}
		model.addAttribute("orderForm", draft);
		model.addAttribute("requestToken", token);
		addCartAttributes(model, session);
		return "customer/order_confirm";
	}
	@PostMapping("/customer/order/place")
	public String placeOrder(@RequestParam("requestToken") String requestToken, Authentication authentication,
			HttpSession session, RedirectAttributes redirectAttributes) {
		String username = authentication.getName();
		if (requestToken.equals(session.getAttribute(LAST_ORDER_TOKEN_KEY))
				&& session.getAttribute(LAST_ORDER_ID_KEY) instanceof Long) {
			return "redirect:/customer/order/saved";
		}
		if (!requestToken.equals(session.getAttribute(CHECKOUT_TOKEN_KEY))) {
			redirectAttributes.addFlashAttribute("orderError", "注文リクエストが無効です。確認画面からやり直してください。");
			return "redirect:/customer/order/confirm";
		}
		if (!orderPreparationService.hasCartItems(session)) {
			return "redirect:/customer/cart";
		}
		OrderForm draft = orderPreparationService.getDraft(session);
		if (draft == null) {
			return "redirect:/customer/order";
		}
		if (!validator.validate(draft).isEmpty()) {
			redirectAttributes.addFlashAttribute("orderError", "注文者情報を再確認してください。");
			return "redirect:/customer/order";
		}
		Cart cart = cartService.getCart(session);
		try {
			Order savedOrder = orderService.placeOrder(draft, cart, username, requestToken);
			completeSuccessfulOrder(session, savedOrder.getId(), requestToken);
			return "redirect:/customer/order/saved";
		} catch (DataIntegrityViolationException ex) {
			Order existing = orderService.findOwnedOrderByToken(requestToken, username);
			if (existing != null) {
				completeSuccessfulOrder(session, existing.getId(), requestToken);
				return "redirect:/customer/order/saved";
			}
			redirectAttributes.addFlashAttribute("orderError", "注文を保存できませんでした。入力内容をご確認ください。");
			return "redirect:/customer/order/confirm";
		} catch (IllegalStateException ex) {
			redirectAttributes.addFlashAttribute("orderError", ex.getMessage());
			return "redirect:/customer/order/confirm";
		}
	}
	@GetMapping("/customer/order/saved")
	public String showSavedOrder(Authentication authentication, HttpSession session, Model model) {
		if (!(session.getAttribute(LAST_ORDER_ID_KEY) instanceof Long orderId)) {
			return "redirect:/customer/cart";
		}
		Order order;
		try {
			order = orderService.getOrderForCustomer(orderId, authentication.getName());
		} catch (IllegalStateException ex) {
			return "redirect:/customer/cart";
		}
		List<OrderItem> items = orderService.getOrderItems(order.getId());
		model.addAttribute("order", order);
		model.addAttribute("orderItems", items);
		return "customer/order_saved";
	}
	private void completeSuccessfulOrder(HttpSession session, Long orderId, String requestToken) {
		session.setAttribute(LAST_ORDER_ID_KEY, orderId);
		session.setAttribute(LAST_ORDER_TOKEN_KEY, requestToken);
		cartService.clearCart(session);
		orderPreparationService.clearDraft(session);
		session.removeAttribute(CHECKOUT_TOKEN_KEY);
	}
	private void addCartAttributes(Model model, HttpSession session) {
		Cart cart = cartService.getCart(session);
		model.addAttribute("cartItems", cart.getItems());
		model.addAttribute("itemCount", cart.getItemCount());
		model.addAttribute("totalQuantity", cart.getTotalQuantity());
		model.addAttribute("totalAmount", cart.getTotalAmount());
	}
}
