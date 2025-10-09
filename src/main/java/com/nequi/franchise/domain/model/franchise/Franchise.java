package com.nequi.franchise.domain.model.franchise;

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
public class Franchise {
    
    private String id;
    private String name;
    
    @Builder.Default
    private List<String> branchIds = new ArrayList<>();
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public Franchise(String name) {
        this.name = name;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.branchIds = new ArrayList<>();
    }
    
    public void updateName(String newName) {
        if (newName == null || newName.trim().isEmpty()) {
            throw new IllegalArgumentException("Franchise name cannot be empty");
        }
        this.name = newName.trim();
        this.updatedAt = LocalDateTime.now();
    }
    
    public void addBranch(String branchId) {
        if (branchId == null || branchId.trim().isEmpty()) {
            throw new IllegalArgumentException("Branch ID cannot be empty");
        }
        if (!this.branchIds.contains(branchId)) {
            this.branchIds.add(branchId);
            this.updatedAt = LocalDateTime.now();
        }
    }
    
    public void removeBranch(String branchId) {
        if (this.branchIds.remove(branchId)) {
            this.updatedAt = LocalDateTime.now();
        }
    }
    
    public boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty();
    }
}
