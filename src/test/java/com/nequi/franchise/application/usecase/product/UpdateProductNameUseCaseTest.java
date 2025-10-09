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
class UpdateProductNameUseCaseTest {
    
    @Mock
    private FranchiseRepository franchiseRepository;
    
    @Mock
    private BranchRepository branchRepository;
    
    @Mock
    private ProductRepository productRepository;
    
    @InjectMocks
    private UpdateProductNameUseCase updateProductNameUseCase;
    
    private String franchiseId;
    private String branchId;
    private String productId;
    private String newName;
    private Branch branch;
    private Product product;
    
    @BeforeEach
    void setUp() {
        franchiseId = "franchise-1";
        branchId = "branch-1";
        productId = "product-1";
        newName = "Updated Product";
        
        branch = Branch.builder()
                .id(branchId)
                .name("Test Branch")
                .franchiseId(franchiseId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        product = Product.builder()
                .id(productId)
                .name("Test Product")
                .stock(10)
                .branchId(branchId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
    
    @Test
    void shouldUpdateProductNameSuccessfully() {
        // Given
        when(franchiseRepository.existsById(franchiseId)).thenReturn(Mono.just(true));
        when(branchRepository.findById(branchId)).thenReturn(Mono.just(branch));
        when(productRepository.findById(productId)).thenReturn(Mono.just(product));
        when(productRepository.existsByNameAndBranchId(newName, branchId)).thenReturn(Mono.just(false));
        when(productRepository.save(any(Product.class))).thenReturn(Mono.just(product));
        
        // When & Then
        StepVerifier.create(updateProductNameUseCase.execute(franchiseId, branchId, productId, newName))
                .expectNext(product)
                .verifyComplete();
    }
    
    @Test
    void shouldUpdateProductNameWhenSameName() {
        // Given
        String sameName = "Test Product";
        when(franchiseRepository.existsById(franchiseId)).thenReturn(Mono.just(true));
        when(branchRepository.findById(branchId)).thenReturn(Mono.just(branch));
        when(productRepository.findById(productId)).thenReturn(Mono.just(product));
        when(productRepository.save(any(Product.class))).thenReturn(Mono.just(product));
        
        // When & Then
        StepVerifier.create(updateProductNameUseCase.execute(franchiseId, branchId, productId, sameName))
                .expectNext(product)
                .verifyComplete();
    }
    
    @Test
    void shouldThrowExceptionWhenProductNameAlreadyExists() {
        // Given
        when(franchiseRepository.existsById(franchiseId)).thenReturn(Mono.just(true));
        when(branchRepository.findById(branchId)).thenReturn(Mono.just(branch));
        when(productRepository.findById(productId)).thenReturn(Mono.just(product));
        when(productRepository.existsByNameAndBranchId(newName, branchId)).thenReturn(Mono.just(true));
        
        // When & Then
        StepVerifier.create(updateProductNameUseCase.execute(franchiseId, branchId, productId, newName))
                .expectError(DuplicateEntityException.class)
                .verify();
    }
}
