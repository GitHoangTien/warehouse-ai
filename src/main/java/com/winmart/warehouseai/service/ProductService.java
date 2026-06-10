package com.winmart.warehouseai.service;

import com.winmart.warehouseai.entity.Product;
import com.winmart.warehouseai.exception.BusinessException;
import com.winmart.warehouseai.exception.ResourceNotFoundException;
import com.winmart.warehouseai.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public List<Product> getAll() {
        return productRepository.findAll();
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm : " + id));
    }

    public Product getBySku(String sku) {
        return productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("SKU không tồn tại: " + sku));
    }

    public Product getByBarcode(String barcode) {
        return productRepository.findByBarcode(barcode)
                .orElseThrow(() -> new ResourceNotFoundException("Barcode không tồn tại: " + barcode));
    }

    public List<Product> search(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    public Product create(Product product) {
        if (productRepository.existsBySku(product.getSku())) {
            throw new BusinessException("SKU đã tồn tại: " + product.getSku());
        }
        return productRepository.save(product);
    }

    public Product update(Long id, Product updated) {
        Product product = getById(id);
        product.setName(updated.getName());
        product.setUnit(updated.getUnit());
        product.setCategory(updated.getCategory());
        return productRepository.save(product);
    }

    public void delete(Long id) {
        Product product = getById(id);
        product.setIsActive(false);         // soft delete
        productRepository.save(product);
    }
}