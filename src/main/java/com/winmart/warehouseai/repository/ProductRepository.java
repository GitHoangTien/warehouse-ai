package com.winmart.warehouseai.repository;

import com.winmart.warehouseai.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    Optional<Product> findByBarcode(String barcode);

    // Tìm sản phẩm theo danh mục
    List<Product> findByCategoryId(Long categoryId);

    // Tìm sản phẩm theo tên (AI dùng để tìm kiếm)
    List<Product> findByNameContainingIgnoreCase(String name);

    boolean existsBySku(String sku);

    boolean existsByBarcode(String barcode);
}