package com.nequi.franchise.domain.model.branch;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Branch {
    
    private String id;
    private String name;
    private String franchiseId;
    
    @Builder.Default
    private List<String> productIds = new ArrayList<>();
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public Branch(String name, String franchiseId) {
        this.name = name;
        this.franchiseId = franchiseId;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.productIds = new ArrayList<>();
    }
    
    public void updateName(String newName) {
        if (newName == null || newName.trim().isEmpty()) {
            throw new IllegalArgumentException("Branch name cannot be empty");
        }
        this.name = newName.trim();
        this.updatedAt = LocalDateTime.now();
    }
    
    public void addProduct(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException("Product ID cannot be empty");
        }
        if (!this.productIds.contains(productId)) {
            this.productIds.add(productId);
            this.updatedAt = LocalDateTime.now();
        }
    }
    
    public void removeProduct(String productId) {
        if (this.productIds.remove(productId)) {
            this.updatedAt = LocalDateTime.now();
        }
    }
    
    public boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty();
    }
    
    public boolean belongsToFranchise(String franchiseId) {
        return this.franchiseId != null && this.franchiseId.equals(franchiseId);
    }
}
