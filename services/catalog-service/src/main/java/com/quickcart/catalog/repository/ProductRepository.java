package com.quickcart.catalog.repository;

import com.quickcart.catalog.domain.Product;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, String> {
  List<Product> findByActiveTrueOrderByNameAsc();
}
