package com.example.stationery.service;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.stationery.dao.StationeryItemDAO;
import com.example.stationery.entity.StationeryItem;

@Service
public class StationeryItemService {
    @Autowired
    private StationeryItemDAO dao;
    public StationeryItem addItem(StationeryItem item) {

        if (item.getItemCode() == null ||
                item.getItemCode().isBlank()) {
            throw new RuntimeException("Item code is required");
        }

        if (dao.existsByItemCode(item.getItemCode())) {
            throw new RuntimeException("Item code already exists");
        }

        if (item.getPrice() == null || item.getPrice() < 0) {
            throw new RuntimeException("Invalid price");
        }

        if (item.getStockQuantity() == null ||
                item.getStockQuantity() < 0) {
            throw new RuntimeException("Invalid stock quantity");
        }

        item.setIsAvailable(
                Boolean.TRUE.equals(item.getIsAvailable())
                        && item.getStockQuantity() > 0
        );

        return dao.save(item);
    }
    public List<StationeryItem> getAllItems() {
        return dao.getAll();
    }
    public StationeryItem getItemById(Long id) {

        return dao.getById(id)
                .orElseThrow(() ->
                    new RuntimeException("Item not found with ID: " + id)
                );
    }
    public StationeryItem updateItem(Long id, StationeryItem newItem) {

        StationeryItem item = getItemById(id);

        if (newItem.getItemCode() == null ||
                newItem.getItemCode().isBlank()) {
            throw new RuntimeException("Item code is required");
        }

        if (dao.existsByItemCode(newItem.getItemCode())
                && !item.getItemCode().equals(newItem.getItemCode())) {
            throw new RuntimeException("Item code already exists");
        }

        if (newItem.getPrice() == null || newItem.getPrice() < 0 ||
                newItem.getStockQuantity() == null ||
                newItem.getStockQuantity() < 0) {
            throw new RuntimeException("Invalid price or stock quantity");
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

        return dao.save(item);
    }
    public String deleteItem(Long id) {

        getItemById(id);

        dao.delete(id);

        return "Stationery item deleted successfully!";
    }
}