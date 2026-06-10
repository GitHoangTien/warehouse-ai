package com.winmart.warehouseai.controller;

import com.winmart.warehouseai.entity.Store;
import com.winmart.warehouseai.service.StoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    @GetMapping
    public ResponseEntity<List<Store>> getAll() {
        return ResponseEntity.ok(storeService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Store> getById(@PathVariable Long id) {
        return ResponseEntity.ok(storeService.getById(id));
    }

    @GetMapping("/region/{regionId}")
    public ResponseEntity<List<Store>> getByRegion(@PathVariable Long regionId) {
        return ResponseEntity.ok(storeService.getByRegion(regionId));
    }

    @PostMapping
    public ResponseEntity<Store> create(@RequestBody Store store) {
        return ResponseEntity.ok(storeService.create(store));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Store> update(@PathVariable Long id,
                                        @RequestBody Store store) {
        return ResponseEntity.ok(storeService.update(id, store));
    }
}