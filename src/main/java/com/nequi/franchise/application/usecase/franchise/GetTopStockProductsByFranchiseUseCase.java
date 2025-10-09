package com.nequi.franchise.application.usecase.franchise;

import com.nequi.franchise.domain.exception.FranchiseNotFoundException;
import com.nequi.franchise.domain.model.product.TopStockProduct;
import com.nequi.franchise.domain.repository.FranchiseRepository;
import com.nequi.franchise.domain.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class GetTopStockProductsByFranchiseUseCase {
    
    private final FranchiseRepository franchiseRepository;
    private final ProductRepository productRepository;
    
    /**
     * Gets the product with the highest stock for each branch in a franchise
     * 
     * @param franchiseId the franchise ID
     * @return Flux<TopStockProduct> the top stock products per branch
     * @throws FranchiseNotFoundException if the franchise doesn't exist
     * @throws IllegalArgumentException if the franchise ID is invalid
     */
    public Flux<TopStockProduct> execute(String franchiseId) {
        log.info("Getting top stock products for franchise ID: {}", franchiseId);
        
        return validateFranchiseId(franchiseId)
                .then(checkFranchiseExists(franchiseId))
                .thenMany(getTopStockProducts(franchiseId))
                .doOnComplete(() -> log.info("Retrieved top stock products for franchise: {}", franchiseId))
                .doOnError(error -> log.error("Error getting top stock products: {}", error.getMessage()));
    }
    
    private Mono<Void> validateFranchiseId(String franchiseId) {
        if (franchiseId == null || franchiseId.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Franchise ID cannot be empty"));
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
    
    private Flux<TopStockProduct> getTopStockProducts(String franchiseId) {
        return productRepository.findTopStockProductsByFranchiseId(franchiseId)
                .doOnNext(topProduct -> log.debug("Found top stock product: {} with stock {} in branch: {}", 
                    topProduct.getProductName(), topProduct.getStock(), topProduct.getBranchName()));
    }
}
