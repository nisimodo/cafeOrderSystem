package com.example.cafeordersystem.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.cafeordersystem.entity.Product;
import com.example.cafeordersystem.type.ProductCategory;

public interface ProductRepository extends JpaRepository<Product, Long> {
	List<Product> findAllByOrderByIdAsc();

	List<Product> findByActiveTrueOrderByIdAsc();

	List<Product> findByCategoryAndActiveTrueOrderByIdAsc(ProductCategory category);

	long countByActiveTrue();

	boolean existsByName(String name);

	boolean existsByNameAndIdNot(String name, Long id);
}