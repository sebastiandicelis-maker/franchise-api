package com.nequi.franchise.infrastructure.web.handler;

import com.nequi.franchise.application.usecase.product.AddProductToBranchUseCase;
import com.nequi.franchise.application.usecase.product.RemoveProductFromBranchUseCase;
import com.nequi.franchise.application.usecase.product.UpdateProductNameUseCase;
import com.nequi.franchise.application.usecase.product.UpdateProductStockUseCase;
import com.nequi.franchise.infrastructure.web.dto.request.CreateProductRequest;
import com.nequi.franchise.infrastructure.web.dto.request.UpdateProductNameRequest;
import com.nequi.franchise.infrastructure.web.dto.request.UpdateProductStockRequest;
import com.nequi.franchise.infrastructure.web.mapper.ProductWebMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Validator;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductHandler {
    
    private final AddProductToBranchUseCase addProductToBranchUseCase;
    private final RemoveProductFromBranchUseCase removeProductFromBranchUseCase;
    private final UpdateProductStockUseCase updateProductStockUseCase;
    private final UpdateProductNameUseCase updateProductNameUseCase;
    private final ProductWebMapper productWebMapper;
    private final Validator validator;
    
    public Mono<ServerResponse> addProduct(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        String branchId = request.pathVariable("branchId");
        log.info("Received request to add product to branch ID: {} in franchise: {}", branchId, franchiseId);
        
        return request.bodyToMono(CreateProductRequest.class)
                .flatMap(this::validateRequest)
                .flatMap(req -> addProductToBranchUseCase.execute(franchiseId, branchId, req.getName(), req.getStock()))
                .map(productWebMapper::toResponse)
                .flatMap(response -> ServerResponse.status(201)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response))
                .doOnSuccess(response -> log.info("Product added successfully to branch: {}", branchId))
                .doOnError(error -> log.error("Error adding product to branch: {}", error.getMessage()));
    }
    
    public Mono<ServerResponse> removeProduct(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        String branchId = request.pathVariable("branchId");
        String productId = request.pathVariable("productId");
        log.info("Received request to remove product ID: {} from branch: {} in franchise: {}", 
            productId, branchId, franchiseId);
        
        return removeProductFromBranchUseCase.execute(franchiseId, branchId, productId)
                .then(ServerResponse.noContent().build())
                .doOnSuccess(response -> log.info("Product removed successfully: {}", productId))
                .doOnError(error -> log.error("Error removing product: {}", error.getMessage()));
    }
    
    public Mono<ServerResponse> updateProductStock(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        String branchId = request.pathVariable("branchId");
        String productId = request.pathVariable("productId");
        log.info("Received request to update stock for product ID: {} in branch: {} in franchise: {}", 
            productId, branchId, franchiseId);
        
        return request.bodyToMono(UpdateProductStockRequest.class)
                .flatMap(this::validateRequest)
                .flatMap(req -> updateProductStockUseCase.execute(franchiseId, branchId, productId, req.getStock()))
                .map(productWebMapper::toResponse)
                .flatMap(response -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response))
                .doOnSuccess(response -> log.info("Product stock updated successfully for ID: {}", productId))
                .doOnError(error -> log.error("Error updating product stock: {}", error.getMessage()));
    }
    
    public Mono<ServerResponse> updateProductName(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        String branchId = request.pathVariable("branchId");
        String productId = request.pathVariable("productId");
        log.info("Received request to update name for product ID: {} in branch: {} in franchise: {}", 
            productId, branchId, franchiseId);
        
        return request.bodyToMono(UpdateProductNameRequest.class)
                .flatMap(this::validateRequest)
                .flatMap(req -> updateProductNameUseCase.execute(franchiseId, branchId, productId, req.getName()))
                .map(productWebMapper::toResponse)
                .flatMap(response -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response))
                .doOnSuccess(response -> log.info("Product name updated successfully for ID: {}", productId))
                .doOnError(error -> log.error("Error updating product name: {}", error.getMessage()));
    }
    
    private <T> Mono<T> validateRequest(T request) {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(request, request.getClass().getSimpleName());
        validator.validate(request, bindingResult);
        
        if (bindingResult.hasErrors()) {
            String errorMessage = bindingResult.getAllErrors().get(0).getDefaultMessage();
            return Mono.error(new IllegalArgumentException(errorMessage));
        }
        
        return Mono.just(request);
    }
}
