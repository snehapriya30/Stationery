package com.example.stationery.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.stationery.entity.StationeryItem;
public interface StationeryItemRepository
        extends JpaRepository<StationeryItem, Long> {
    boolean existsByItemCode(String itemCode);
}