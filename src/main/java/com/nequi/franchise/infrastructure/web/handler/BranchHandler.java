package com.nequi.franchise.infrastructure.web.handler;

import com.nequi.franchise.application.usecase.branch.AddBranchToFranchiseUseCase;
import com.nequi.franchise.application.usecase.branch.UpdateBranchNameUseCase;
import com.nequi.franchise.infrastructure.web.dto.request.CreateBranchRequest;
import com.nequi.franchise.infrastructure.web.dto.request.UpdateBranchNameRequest;
import com.nequi.franchise.infrastructure.web.mapper.BranchWebMapper;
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
public class BranchHandler {
    
    private final AddBranchToFranchiseUseCase addBranchToFranchiseUseCase;
    private final UpdateBranchNameUseCase updateBranchNameUseCase;
    private final BranchWebMapper branchWebMapper;
    private final Validator validator;
    
    /**
     * Handles the creation of a new branch for a franchise
     */
    public Mono<ServerResponse> addBranch(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        log.info("Received request to add branch to franchise ID: {}", franchiseId);
        
        return request.bodyToMono(CreateBranchRequest.class)
                .flatMap(this::validateRequest)
                .flatMap(req -> addBranchToFranchiseUseCase.execute(franchiseId, req.getName()))
                .map(branchWebMapper::toResponse)
                .flatMap(response -> ServerResponse.status(201)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response))
                .doOnSuccess(response -> log.info("Branch added successfully to franchise: {}", franchiseId))
                .doOnError(error -> log.error("Error adding branch to franchise: {}", error.getMessage()));
    }
    
    /**
     * Handles the update of a branch name
     */
    public Mono<ServerResponse> updateBranchName(ServerRequest request) {
        String franchiseId = request.pathVariable("franchiseId");
        String branchId = request.pathVariable("branchId");
        log.info("Received request to update branch name for ID: {} in franchise: {}", branchId, franchiseId);
        
        return request.bodyToMono(UpdateBranchNameRequest.class)
                .flatMap(this::validateRequest)
                .flatMap(req -> updateBranchNameUseCase.execute(franchiseId, branchId, req.getName()))
                .map(branchWebMapper::toResponse)
                .flatMap(response -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response))
                .doOnSuccess(response -> log.info("Branch name updated successfully for ID: {}", branchId))
                .doOnError(error -> log.error("Error updating branch name: {}", error.getMessage()));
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
