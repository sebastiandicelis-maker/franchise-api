package com.nequi.franchise.infrastructure.entrypoints.handler;

import com.nequi.franchise.domain.api.ProductServicePort;
import com.nequi.franchise.domain.enums.TechnicalMessage;
import com.nequi.franchise.domain.exceptions.BusinessException;
import com.nequi.franchise.domain.exceptions.TechnicalException;
import com.nequi.franchise.infrastructure.entrypoints.dto.CreateProductRequest;
import com.nequi.franchise.infrastructure.entrypoints.dto.ProductDTO;
import com.nequi.franchise.infrastructure.entrypoints.dto.UpdateProductNameRequest;
import com.nequi.franchise.infrastructure.entrypoints.dto.UpdateProductStockRequest;
import com.nequi.franchise.infrastructure.entrypoints.mapper.ProductMapper;
import com.nequi.franchise.infrastructure.entrypoints.util.APIResponse;
import com.nequi.franchise.infrastructure.entrypoints.util.ErrorDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;
import reactor.util.context.Context;

import java.time.Instant;
import java.util.List;

import static com.nequi.franchise.infrastructure.entrypoints.util.Constants.X_MESSAGE_ID;
import static com.nequi.franchise.infrastructure.entrypoints.util.Constants.PRODUCT_ERROR;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductHandlerImpl {

	private final ProductServicePort productServicePort;
	private final ProductMapper productMapper;

	public Mono<ServerResponse> addProductToBranch(ServerRequest request) {
		String branchId = request.pathVariable("branchId");
		String messageId = getMessageId(request);
		
		return request.bodyToMono(CreateProductRequest.class)
				.flatMap(req -> productServicePort.addProductToBranch(branchId, req.getName(), req.getStock())
						.doOnSuccess(product -> log.info("Product added successfully with messageId: {}", messageId))
				)
				.map(productMapper::productToDTO)
				.flatMap(productDTO -> ServerResponse
						.status(HttpStatus.CREATED)
						.bodyValue(productDTO))
				.contextWrite(Context.of(X_MESSAGE_ID, messageId))
				.doOnError(ex -> log.error(PRODUCT_ERROR, ex))
				.onErrorResume(BusinessException.class, ex -> buildErrorResponse(
						HttpStatus.BAD_REQUEST,
						messageId,
						TechnicalMessage.INVALID_PARAMETERS,
						List.of(ErrorDTO.builder()
								.code(ex.getTechnicalMessage().getCode())
								.message(ex.getTechnicalMessage().getMessage())
								.param(ex.getTechnicalMessage().getParam())
								.build())))
				.onErrorResume(TechnicalException.class, ex -> buildErrorResponse(
						HttpStatus.INTERNAL_SERVER_ERROR,
						messageId,
						TechnicalMessage.INTERNAL_ERROR,
						List.of(ErrorDTO.builder()
								.code(ex.getTechnicalMessage().getCode())
								.message(ex.getTechnicalMessage().getMessage())
								.param(ex.getTechnicalMessage().getParam())
								.build())))
				.onErrorResume(ex -> {
					log.error("Unexpected error occurred for messageId: {}", messageId, ex);
					return buildErrorResponse(
							HttpStatus.INTERNAL_SERVER_ERROR,
							messageId,
							TechnicalMessage.INTERNAL_ERROR,
							List.of(ErrorDTO.builder()
									.code(TechnicalMessage.INTERNAL_ERROR.getCode())
									.message(TechnicalMessage.INTERNAL_ERROR.getMessage())
									.build()));
				});
	}

	public Mono<ServerResponse> removeProductFromBranch(ServerRequest request) {
		String branchId = request.pathVariable("branchId");
		String productId = request.pathVariable("productId");
		String messageId = getMessageId(request);
		
		return productServicePort.removeProductFromBranch(branchId, productId)
				.map(productMapper::productToDTO)
				.flatMap(productDTO -> ServerResponse.ok().bodyValue(productDTO))
				.contextWrite(Context.of(X_MESSAGE_ID, messageId))
				.doOnSuccess(product -> log.info("Product removed successfully with messageId: {}", messageId))
				.doOnError(ex -> log.error(PRODUCT_ERROR, ex))
				.onErrorResume(BusinessException.class, ex -> buildErrorResponse(
						HttpStatus.BAD_REQUEST,
						messageId,
						TechnicalMessage.INVALID_PARAMETERS,
						List.of(ErrorDTO.builder()
								.code(ex.getTechnicalMessage().getCode())
								.message(ex.getTechnicalMessage().getMessage())
								.param(ex.getTechnicalMessage().getParam())
								.build())))
				.onErrorResume(TechnicalException.class, ex -> buildErrorResponse(
						HttpStatus.INTERNAL_SERVER_ERROR,
						messageId,
						TechnicalMessage.INTERNAL_ERROR,
						List.of(ErrorDTO.builder()
								.code(ex.getTechnicalMessage().getCode())
								.message(ex.getTechnicalMessage().getMessage())
								.param(ex.getTechnicalMessage().getParam())
								.build())))
				.onErrorResume(ex -> {
					log.error("Unexpected error occurred for messageId: {}", messageId, ex);
					return buildErrorResponse(
							HttpStatus.INTERNAL_SERVER_ERROR,
							messageId,
							TechnicalMessage.INTERNAL_ERROR,
							List.of(ErrorDTO.builder()
									.code(TechnicalMessage.INTERNAL_ERROR.getCode())
									.message(TechnicalMessage.INTERNAL_ERROR.getMessage())
									.build()));
				});
	}

	public Mono<ServerResponse> updateProductStock(ServerRequest request) {
		String productId = request.pathVariable("productId");
		String messageId = getMessageId(request);
		
		return request.bodyToMono(UpdateProductStockRequest.class)
				.flatMap(req -> productServicePort.updateProductStock(productId, req.getStock())
						.doOnSuccess(product -> log.info("Product stock updated successfully with messageId: {}", messageId))
				)
				.map(productMapper::productToDTO)
				.flatMap(productDTO -> ServerResponse.ok().bodyValue(productDTO))
				.contextWrite(Context.of(X_MESSAGE_ID, messageId))
				.doOnError(ex -> log.error(PRODUCT_ERROR, ex))
				.onErrorResume(BusinessException.class, ex -> buildErrorResponse(
						HttpStatus.BAD_REQUEST,
						messageId,
						TechnicalMessage.INVALID_PARAMETERS,
						List.of(ErrorDTO.builder()
								.code(ex.getTechnicalMessage().getCode())
								.message(ex.getTechnicalMessage().getMessage())
								.param(ex.getTechnicalMessage().getParam())
								.build())))
				.onErrorResume(TechnicalException.class, ex -> buildErrorResponse(
						HttpStatus.INTERNAL_SERVER_ERROR,
						messageId,
						TechnicalMessage.INTERNAL_ERROR,
						List.of(ErrorDTO.builder()
								.code(ex.getTechnicalMessage().getCode())
								.message(ex.getTechnicalMessage().getMessage())
								.param(ex.getTechnicalMessage().getParam())
								.build())))
				.onErrorResume(ex -> {
					log.error("Unexpected error occurred for messageId: {}", messageId, ex);
					return buildErrorResponse(
							HttpStatus.INTERNAL_SERVER_ERROR,
							messageId,
							TechnicalMessage.INTERNAL_ERROR,
							List.of(ErrorDTO.builder()
									.code(TechnicalMessage.INTERNAL_ERROR.getCode())
									.message(TechnicalMessage.INTERNAL_ERROR.getMessage())
									.build()));
				});
	}

	public Mono<ServerResponse> updateProductName(ServerRequest request) {
		String productId = request.pathVariable("productId");
		String messageId = getMessageId(request);
		
		return request.bodyToMono(UpdateProductNameRequest.class)
				.flatMap(req -> productServicePort.updateProductName(productId, req.getName())
						.doOnSuccess(product -> log.info("Product name updated successfully with messageId: {}", messageId))
				)
				.map(productMapper::productToDTO)
				.flatMap(productDTO -> ServerResponse.ok().bodyValue(productDTO))
				.contextWrite(Context.of(X_MESSAGE_ID, messageId))
				.doOnError(ex -> log.error(PRODUCT_ERROR, ex))
				.onErrorResume(BusinessException.class, ex -> buildErrorResponse(
						HttpStatus.BAD_REQUEST,
						messageId,
						TechnicalMessage.INVALID_PARAMETERS,
						List.of(ErrorDTO.builder()
								.code(ex.getTechnicalMessage().getCode())
								.message(ex.getTechnicalMessage().getMessage())
								.param(ex.getTechnicalMessage().getParam())
								.build())))
				.onErrorResume(TechnicalException.class, ex -> buildErrorResponse(
						HttpStatus.INTERNAL_SERVER_ERROR,
						messageId,
						TechnicalMessage.INTERNAL_ERROR,
						List.of(ErrorDTO.builder()
								.code(ex.getTechnicalMessage().getCode())
								.message(ex.getTechnicalMessage().getMessage())
								.param(ex.getTechnicalMessage().getParam())
								.build())))
				.onErrorResume(ex -> {
					log.error("Unexpected error occurred for messageId: {}", messageId, ex);
					return buildErrorResponse(
							HttpStatus.INTERNAL_SERVER_ERROR,
							messageId,
							TechnicalMessage.INTERNAL_ERROR,
							List.of(ErrorDTO.builder()
									.code(TechnicalMessage.INTERNAL_ERROR.getCode())
									.message(TechnicalMessage.INTERNAL_ERROR.getMessage())
									.build()));
				});
	}

	public Mono<ServerResponse> getProductById(ServerRequest request) {
		String productId = request.pathVariable("productId");
		String messageId = getMessageId(request);
		
		return productServicePort.getProductById(productId)
				.map(productMapper::productToDTO)
				.flatMap(productDTO -> ServerResponse.ok().bodyValue(productDTO))
				.contextWrite(Context.of(X_MESSAGE_ID, messageId))
				.doOnError(ex -> log.error(PRODUCT_ERROR, ex))
				.onErrorResume(BusinessException.class, ex -> buildErrorResponse(
						HttpStatus.BAD_REQUEST,
						messageId,
						TechnicalMessage.INVALID_PARAMETERS,
						List.of(ErrorDTO.builder()
								.code(ex.getTechnicalMessage().getCode())
								.message(ex.getTechnicalMessage().getMessage())
								.param(ex.getTechnicalMessage().getParam())
								.build())))
				.onErrorResume(TechnicalException.class, ex -> buildErrorResponse(
						HttpStatus.INTERNAL_SERVER_ERROR,
						messageId,
						TechnicalMessage.INTERNAL_ERROR,
						List.of(ErrorDTO.builder()
								.code(ex.getTechnicalMessage().getCode())
								.message(ex.getTechnicalMessage().getMessage())
								.param(ex.getTechnicalMessage().getParam())
								.build())))
				.onErrorResume(ex -> {
					log.error("Unexpected error occurred for messageId: {}", messageId, ex);
					return buildErrorResponse(
							HttpStatus.INTERNAL_SERVER_ERROR,
							messageId,
							TechnicalMessage.INTERNAL_ERROR,
							List.of(ErrorDTO.builder()
									.code(TechnicalMessage.INTERNAL_ERROR.getCode())
									.message(TechnicalMessage.INTERNAL_ERROR.getMessage())
									.build()));
				});
	}

	private Mono<ServerResponse> buildErrorResponse(HttpStatus httpStatus, String identifier, TechnicalMessage error,
													List<ErrorDTO> errors) {
		return Mono.defer(() -> {
			APIResponse apiErrorResponse = APIResponse
					.builder()
					.code(error.getCode())
					.message(error.getMessage())
					.identifier(identifier)
					.date(Instant.now().toString())
					.errors(errors)
					.build();
			return ServerResponse.status(httpStatus)
					.bodyValue(apiErrorResponse);
		});
	}

	private String getMessageId(ServerRequest serverRequest) {
		String messageId = serverRequest.headers().firstHeader(X_MESSAGE_ID);
		return messageId != null ? messageId : "default-" + System.currentTimeMillis();
	}
}
