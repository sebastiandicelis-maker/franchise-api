package com.nequi.franchise.application.usecase.product;

import com.nequi.franchise.domain.exception.BranchNotFoundException;
import com.nequi.franchise.domain.exception.DuplicateEntityException;
import com.nequi.franchise.domain.exception.FranchiseNotFoundException;
import com.nequi.franchise.domain.model.branch.Branch;
import com.nequi.franchise.domain.model.product.Product;
import com.nequi.franchise.domain.repository.BranchRepository;
import com.nequi.franchise.domain.repository.FranchiseRepository;
import com.nequi.franchise.domain.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AddProductToBranchUseCaseTest {
    
    @Mock
    private FranchiseRepository franchiseRepository;
    
    @Mock
    private BranchRepository branchRepository;
    
    @Mock
    private ProductRepository productRepository;
    
    @InjectMocks
    private AddProductToBranchUseCase addProductToBranchUseCase;
    
    private String franchiseId;
    private String branchId;
    private String productName;
    private Integer stock;
    private Branch branch;
    private Product product;
    
    @BeforeEach
    void setUp() {
        franchiseId = "franchise-1";
        branchId = "branch-1";
        productName = "Test Product";
        stock = 10;
        
        branch = Branch.builder()
                .id(branchId)
                .name("Test Branch")
                .franchiseId(franchiseId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        product = Product.builder()
                .id("product-1")
                .name(productName)
                .stock(stock)
                .branchId(branchId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
    
    @Test
    void shouldAddProductToBranchSuccessfully() {
        // Given
        when(franchiseRepository.existsById(franchiseId)).thenReturn(Mono.just(true));
        when(branchRepository.findById(branchId)).thenReturn(Mono.just(branch));
        when(productRepository.existsByNameAndBranchId(productName, branchId)).thenReturn(Mono.just(false));
        when(productRepository.save(any(Product.class))).thenReturn(Mono.just(product));
        when(branchRepository.save(any(Branch.class))).thenReturn(Mono.just(branch));
        
        // When & Then
        StepVerifier.create(addProductToBranchUseCase.execute(franchiseId, branchId, productName, stock))
                .expectNext(product)
                .verifyComplete();
    }
    
}
