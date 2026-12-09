package com.example.cafeordersystem.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

public class OrderItemTest {
	@Test
	void testSubtotalForTwoItems() {
		OrderItem item = new OrderItem(1L, 1L, "ブレンドコーヒー", new BigDecimal("350.00"), 2);
		BigDecimal expected = new BigDecimal("700.00");
		BigDecimal actual = item.getSubtotal();
		assertEquals(expected, actual);
	}

	@Test
	void testSubtotalForOneItem() {
		OrderItem item = new OrderItem(1L, 2L, "チーズケーキ", new BigDecimal("450.00"), 1);
		BigDecimal expected = new BigDecimal("450.00");
		BigDecimal actual = item.getSubtotal();
		assertEquals(expected, actual);
	}

	@Test
	void testSubtotalForThreeItems() {
		OrderItem item = new OrderItem(1L, 3L, "カフェラテ", new BigDecimal("400.00"), 3);
		BigDecimal expected = new BigDecimal("1200.00");
		BigDecimal actual = item.getSubtotal();
		assertEquals(expected, actual);
	}

	@Test
	void testQuantity() {
		OrderItem item = new OrderItem(1L, 1L, "ブレンドコーヒー", new BigDecimal("350.00"), 2);
		int expected = 2;
		int actual = item.getQuantity();
		assertEquals(expected, actual);
	}
}
