package com.winmart.warehouseai.repository;

import com.winmart.warehouseai.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StoreRepository extends JpaRepository<Store, Long> {

    Optional<Store> findByCode(String code);

    // Lấy tất cả chi nhánh theo vùng
    List<Store> findByRegionId(Long regionId);

    // Lấy chi nhánh đang hoạt động
    List<Store> findByIsActiveTrue();
}