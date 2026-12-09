package com.example.cafeordersystem.validation;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.example.cafeordersystem.form.OrderForm;
import com.example.cafeordersystem.form.ProductForm;
import com.example.cafeordersystem.type.ProductCategory;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

public class FormValidationTest {
	private static ValidatorFactory validatorFactory;
	private static Validator validator;

	@BeforeAll
	static void setUp() {
		validatorFactory = Validation.buildDefaultValidatorFactory();
		validator = validatorFactory.getValidator();
	}

	@AfterAll
	static void tearDown() {
		if (validatorFactory != null) {
			validatorFactory.close();
		}
	}

	@Test
	void validOrderForm() {
		OrderForm form = createValidOrderForm();
		assertTrue(validator.validate(form).isEmpty());
	}

	@Test
	void orderFormNameIsBlank() {
		OrderForm form = createValidOrderForm();
		form.setCustomerName("");
		assertFalse(validator.validate(form).isEmpty());
	}

	@Test
	void orderFormEmailIsInvalid() {
		OrderForm form = createValidOrderForm();
		form.setEmail("invalid-email");
		assertFalse(validator.validate(form).isEmpty());
	}

	@Test
	void orderFormPhoneIsInvalid() {
		OrderForm form = createValidOrderForm();
		form.setPhoneNumber("123");
		assertFalse(validator.validate(form).isEmpty());
	}

	@Test
	void validProductForm() {
		ProductForm form = createValidProductForm();
		assertTrue(validator.validate(form).isEmpty());
	}

	@Test
	void productNameIsBlank() {
		ProductForm form = createValidProductForm();
		form.setName("");
		assertFalse(validator.validate(form).isEmpty());
	}

	@Test
	void productPriceIsNegative() {
		ProductForm form = createValidProductForm();
		form.setPrice(new BigDecimal("-100"));
		assertFalse(validator.validate(form).isEmpty());
	}

	@Test
	void productCategoryIsNull() {
		ProductForm form = createValidProductForm();
		form.setCategory(null);
		assertFalse(validator.validate(form).isEmpty());
	}

	private OrderForm createValidOrderForm() {
		OrderForm form = new OrderForm();
		form.setCustomerName("山田太郎");
		form.setEmail("taro@example.com");
		form.setPhoneNumber("09012345678");
		return form;
	}

	private ProductForm createValidProductForm() {
		ProductForm form = new ProductForm();
		form.setName("テストドリンク");
		form.setDescription("テスト用の商品です。");
		form.setPrice(new BigDecimal("350.00"));
		form.setCategory(ProductCategory.DRINK);
		return form;
	}
}