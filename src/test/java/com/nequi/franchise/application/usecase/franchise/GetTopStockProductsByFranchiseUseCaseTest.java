package com.nequi.franchise.application.usecase.franchise;

import com.nequi.franchise.domain.exception.FranchiseNotFoundException;
import com.nequi.franchise.domain.model.product.TopStockProduct;
import com.nequi.franchise.domain.repository.FranchiseRepository;
import com.nequi.franchise.domain.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetTopStockProductsByFranchiseUseCaseTest {
    
    @Mock
    private FranchiseRepository franchiseRepository;
    
    @Mock
    private ProductRepository productRepository;
    
    @InjectMocks
    private GetTopStockProductsByFranchiseUseCase getTopStockProductsByFranchiseUseCase;
    
    private String franchiseId;
    private TopStockProduct topStockProduct;
    
    @BeforeEach
    void setUp() {
        franchiseId = "franchise-1";
        
        topStockProduct = TopStockProduct.builder()
                .branchId("branch-1")
                .branchName("Test Branch")
                .productId("product-1")
                .productName("Test Product")
                .stock(100)
                .build();
    }
    
    @Test
    void shouldGetTopStockProductsSuccessfully() {
        // Given
        when(franchiseRepository.existsById(franchiseId)).thenReturn(Mono.just(true));
        when(productRepository.findTopStockProductsByFranchiseId(franchiseId)).thenReturn(Flux.just(topStockProduct));
        
        // When & Then
        StepVerifier.create(getTopStockProductsByFranchiseUseCase.execute(franchiseId))
                .expectNext(topStockProduct)
                .verifyComplete();
    }
}
