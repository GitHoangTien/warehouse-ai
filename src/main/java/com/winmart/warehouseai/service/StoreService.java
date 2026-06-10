package com.winmart.warehouseai.service;

import com.winmart.warehouseai.entity.Store;
import com.winmart.warehouseai.exception.BusinessException;
import com.winmart.warehouseai.exception.ResourceNotFoundException;
import com.winmart.warehouseai.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StoreService {

    private final StoreRepository storeRepository;

    public List<Store> getAll() {
        return storeRepository.findByIsActiveTrue();
    }

    public Store getById(Long id) {
        return storeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Chi nhánh không tồn tại: " , id));
    }

    public List<Store> getByRegion(Long regionId) {
        return storeRepository.findByRegionId(regionId);
    }

    public Store create(Store store) {
        if (storeRepository.findByCode(store.getCode()).isPresent()) {
            throw new BusinessException("Mã chi nhánh đã tồn tại: " + store.getCode());
        }
        return storeRepository.save(store);
    }

    public Store update(Long id, Store updated) {
        Store store = getById(id);
        store.setName(updated.getName());
        store.setAddress(updated.getAddress());
        store.setPhone(updated.getPhone());
        return storeRepository.save(store);
    }
}