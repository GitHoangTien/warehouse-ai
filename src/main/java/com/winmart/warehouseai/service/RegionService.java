package com.winmart.warehouseai.service;

import com.winmart.warehouseai.entity.Region;
import com.winmart.warehouseai.exception.BusinessException;
import com.winmart.warehouseai.exception.ResourceNotFoundException;
import com.winmart.warehouseai.repository.RegionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RegionService {

    private final RegionRepository regionRepository;

    public List<Region> getAll() {
        return regionRepository.findAll();
    }

    public Region getById(Long id) {
        return regionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Region không tồn tại: " , id));
    }

    public Region create(Region region) {
        if (regionRepository.existsByCode(region.getCode())) {
            throw new BusinessException("Mã vùng đã tồn tại: " + region.getCode());
        }
        return regionRepository.save(region);
    }

    public void delete(Long id) {
        regionRepository.deleteById(id);
    }
}