package com.nequi.franchise.infrastructure.web.handler;

import com.nequi.franchise.application.usecase.franchise.CreateFranchiseUseCase;
import com.nequi.franchise.application.usecase.franchise.GetTopStockProductsByFranchiseUseCase;
import com.nequi.franchise.application.usecase.franchise.UpdateFranchiseNameUseCase;
import com.nequi.franchise.infrastructure.web.dto.request.CreateFranchiseRequest;
import com.nequi.franchise.infrastructure.web.dto.request.UpdateFranchiseNameRequest;
import com.nequi.franchise.infrastructure.web.mapper.FranchiseWebMapper;
import com.nequi.franchise.infrastructure.web.mapper.TopStockProductWebMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Validator;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class FranchiseHandler {
    
    private final CreateFranchiseUseCase createFranchiseUseCase;
    private final UpdateFranchiseNameUseCase updateFranchiseNameUseCase;
    private final GetTopStockProductsByFranchiseUseCase getTopStockProductsByFranchiseUseCase;
    private final FranchiseWebMapper franchiseWebMapper;
    private final TopStockProductWebMapper topStockProductWebMapper;
    private final Validator validator;
    
    public Mono<ServerResponse> createFranchise(ServerRequest request) {
        log.info("Received request to create franchise");
        
        return request.bodyToMono(CreateFranchiseRequest.class)
                .flatMap(this::validateRequest)
                .flatMap(req -> createFranchiseUseCase.execute(req.getName()))
                .map(franchiseWebMapper::toResponse)
                .flatMap(response -> ServerResponse.status(201)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response))
                .doOnSuccess(response -> log.info("Franchise created successfully"))
                .doOnError(error -> log.error("Error creating franchise: {}", error.getMessage()));
    }
    
    public Mono<ServerResponse> updateFranchiseName(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        log.info("Received request to update franchise name for ID: {}", franchiseId);
        
        return request.bodyToMono(UpdateFranchiseNameRequest.class)
                .flatMap(this::validateRequest)
                .flatMap(req -> updateFranchiseNameUseCase.execute(franchiseId, req.getName()))
                .map(franchiseWebMapper::toResponse)
                .flatMap(response -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response))
                .doOnSuccess(response -> log.info("Franchise name updated successfully for ID: {}", franchiseId))
                .doOnError(error -> log.error("Error updating franchise name: {}", error.getMessage()));
    }
    
    public Mono<ServerResponse> getTopStockProducts(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        log.info("Received request to get top stock products for franchise ID: {}", franchiseId);
        
        return getTopStockProductsByFranchiseUseCase.execute(franchiseId)
                .map(topStockProductWebMapper::toResponse)
                .collectList()
                .flatMap(response -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response))
                .doOnSuccess(response -> log.info("Top stock products retrieved successfully for franchise: {}", franchiseId))
                .doOnError(error -> log.error("Error getting top stock products: {}", error.getMessage()));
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
