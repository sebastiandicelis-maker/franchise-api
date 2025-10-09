package com.nequi.franchise.domain.model.product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    
    private String id;
    private String name;
    private Integer stock;
    private String branchId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public Product(String name, Integer stock, String branchId) {
        this.name = name;
        this.stock = stock;
        this.branchId = branchId;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        validateStock(stock);
    }
    
    public void updateName(String newName) {
        if (newName == null || newName.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty");
        }
        this.name = newName.trim();
        this.updatedAt = LocalDateTime.now();
    }
    
    public void updateStock(Integer newStock) {
        validateStock(newStock);
        this.stock = newStock;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void increaseStock(Integer quantity) {
        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException("Stock increase quantity must be non-negative");
        }
        this.stock += quantity;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void decreaseStock(Integer quantity) {
        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException("Stock decrease quantity must be non-negative");
        }
        if (this.stock < quantity) {
            throw new IllegalArgumentException("Insufficient stock available");
        }
        this.stock -= quantity;
        this.updatedAt = LocalDateTime.now();
    }
    
    public boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty();
    }
    
    public boolean isValidStock(Integer stock) {
        return stock != null && stock >= 0;
    }
    
    public boolean belongsToBranch(String branchId) {
        return this.branchId != null && this.branchId.equals(branchId);
    }
    
    private void validateStock(Integer stock) {
        if (stock == null || stock < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative");
        }
    }
}
