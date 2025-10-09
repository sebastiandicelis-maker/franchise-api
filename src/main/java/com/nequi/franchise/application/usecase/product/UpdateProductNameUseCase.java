package com.nequi.franchise.application.usecase.product;

import com.nequi.franchise.domain.exception.BranchNotFoundException;
import com.nequi.franchise.domain.exception.DuplicateEntityException;
import com.nequi.franchise.domain.exception.FranchiseNotFoundException;
import com.nequi.franchise.domain.exception.ProductNotFoundException;
import com.nequi.franchise.domain.model.branch.Branch;
import com.nequi.franchise.domain.model.product.Product;
import com.nequi.franchise.domain.repository.BranchRepository;
import com.nequi.franchise.domain.repository.FranchiseRepository;
import com.nequi.franchise.domain.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpdateProductNameUseCase {
    
    private final FranchiseRepository franchiseRepository;
    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;
    
    /**
     * Updates the name of an existing product
     * 
     * @param franchiseId the franchise ID
     * @param branchId the branch ID
     * @param productId the product ID
     * @param newName the new product name
     * @return Mono<Product> the updated product
     * @throws FranchiseNotFoundException if the franchise doesn't exist
     * @throws BranchNotFoundException if the branch doesn't exist or doesn't belong to the franchise
     * @throws ProductNotFoundException if the product doesn't exist or doesn't belong to the branch
     * @throws IllegalArgumentException if inputs are invalid
     * @throws DuplicateEntityException if a product with the same name already exists in the branch
     */
    public Mono<Product> execute(String franchiseId, String branchId, String productId, String newName) {
        log.info("Updating name to '{}' for product ID: {} in branch: {} in franchise: {}", 
            newName, productId, branchId, franchiseId);
        
        return validateInputs(franchiseId, branchId, productId, newName)
                .then(checkFranchiseExists(franchiseId))
                .then(branchRepository.findById(branchId))
                .switchIfEmpty(Mono.error(BranchNotFoundException.byId(branchId)))
                .flatMap(branch -> validateBranchBelongsToFranchise(branch, franchiseId))
                .then(productRepository.findById(productId))
                .switchIfEmpty(Mono.error(ProductNotFoundException.byId(productId)))
                .flatMap(product -> validateProductBelongsToBranch(product, branchId))
                .flatMap(product -> checkProductNameUniqueness(product, newName))
                .flatMap(product -> updateProductName(product, newName))
                .doOnSuccess(product -> log.info("Product name updated successfully for ID: {}", productId))
                .doOnError(error -> log.error("Error updating product name: {}", error.getMessage()));
    }
    
    private Mono<Void> validateInputs(String franchiseId, String branchId, String productId, String newName) {
        if (franchiseId == null || franchiseId.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Franchise ID cannot be empty"));
        }
        
        if (branchId == null || branchId.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Branch ID cannot be empty"));
        }
        
        if (productId == null || productId.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Product ID cannot be empty"));
        }
        
        if (newName == null || newName.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Product name cannot be empty"));
        }
        
        return Mono.empty();
    }
    
    private Mono<Void> checkFranchiseExists(String franchiseId) {
        return franchiseRepository.existsById(franchiseId)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(FranchiseNotFoundException.byId(franchiseId));
                    }
                    return Mono.empty();
                });
    }
    
    private Mono<Branch> validateBranchBelongsToFranchise(Branch branch, String franchiseId) {
        if (!branch.belongsToFranchise(franchiseId)) {
            return Mono.error(BranchNotFoundException.inFranchise(branch.getId(), franchiseId));
        }
        return Mono.just(branch);
    }
    
    private Mono<Product> validateProductBelongsToBranch(Product product, String branchId) {
        if (!product.belongsToBranch(branchId)) {
            return Mono.error(ProductNotFoundException.byNameAndBranch(product.getName(), branchId));
        }
        return Mono.just(product);
    }
    
    private Mono<Product> checkProductNameUniqueness(Product product, String newName) {
        // If the new name is the same as the current name, no need to check uniqueness
        if (product.getName().equals(newName.trim())) {
            return Mono.just(product);
        }
        
        return productRepository.existsByNameAndBranchId(newName.trim(), product.getBranchId())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(DuplicateEntityException.product(newName.trim(), product.getBranchId()));
                    }
                    return Mono.just(product);
                });
    }
    
    private Mono<Product> updateProductName(Product product, String newName) {
        product.updateName(newName);
        return productRepository.save(product);
    }
}
