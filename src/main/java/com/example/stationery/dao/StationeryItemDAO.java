package com.example.stationery.dao;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import com.example.stationery.entity.StationeryItem;
import com.example.stationery.repository.StationeryItemRepository;
@Repository
public class StationeryItemDAO {
    @Autowired
    private StationeryItemRepository repository;
    public StationeryItem save(StationeryItem item) {
        return repository.save(item);
    }
    public List<StationeryItem> getAll() {
        return repository.findAll();
    }
    public Optional<StationeryItem> getById(Long id) {
        return repository.findById(id);
    }
    public void delete(Long id) {
        repository.deleteById(id);
    }
    public boolean existsByItemCode(String itemCode) {
        return repository.existsByItemCode(itemCode);
    }
}