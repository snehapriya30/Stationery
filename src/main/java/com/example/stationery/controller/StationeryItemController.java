package com.example.stationery.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

import com.example.stationery.entity.StationeryItem;
import com.example.stationery.repository.StationeryItemRepository;
@RestController
@Component
@RequestMapping("/api/stationery-items")
@CrossOrigin(origins = "*")
public class StationeryItemController {
    @Autowired
    private StationeryItemRepository repository;
    @PostMapping
    public ResponseEntity<?> addItem(
            @RequestBody StationeryItem item) {
        if (item.getItemCode() == null ||
                item.getItemCode().isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Item code is required");
        }
        if (repository.existsByItemCode(item.getItemCode())) {
            return ResponseEntity.badRequest()
                    .body("Item code already exists");
        }

        if (item.getStockQuantity() == null ||
                item.getStockQuantity() < 0 ||
                item.getPrice() == null ||
                item.getPrice() < 0) {
            return ResponseEntity.badRequest()
                    .body("Invalid price or stock quantity");
        }

        item.setIsAvailable(
                Boolean.TRUE.equals(item.getIsAvailable())
                        && item.getStockQuantity() > 0
        );

        return ResponseEntity.ok(repository.save(item));
    }
    @GetMapping
    public List<StationeryItem> getAllItems() {

        return repository.findAll();
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getItemById(@PathVariable Long id) {

        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    @PutMapping("/{id}")
    public ResponseEntity<?> updateItem(
            @PathVariable Long id,
            @RequestBody StationeryItem newItem) {

        return repository.findById(id).map(item -> {

            if (newItem.getItemCode() == null ||
                    newItem.getItemCode().isBlank()) {
                return ResponseEntity.badRequest()
                        .body("Item code is required");
            }

            if (repository.existsByItemCode(newItem.getItemCode())
                    && !item.getItemCode().equals(newItem.getItemCode())) {
                return ResponseEntity.badRequest()
                        .body("Item code already exists");
            }

            if (newItem.getPrice() == null ||
                    newItem.getPrice() < 0 ||
                    newItem.getStockQuantity() == null ||
                    newItem.getStockQuantity() < 0) {
                return ResponseEntity.badRequest()
                        .body("Invalid price or stock quantity");
            }

            item.setItemName(newItem.getItemName());
            item.setBrand(newItem.getBrand());
            item.setCategory(newItem.getCategory());
            item.setItemCode(newItem.getItemCode());
            item.setPrice(newItem.getPrice());
            item.setStockQuantity(newItem.getStockQuantity());

            item.setIsAvailable(
                    Boolean.TRUE.equals(newItem.getIsAvailable())
                            && newItem.getStockQuantity() > 0
            );

            return ResponseEntity.ok(repository.save(item));

        }).orElse(ResponseEntity.notFound().build());
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteItem(@PathVariable Long id) {

        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);

        return ResponseEntity.ok("Item deleted successfully!");
    }
}