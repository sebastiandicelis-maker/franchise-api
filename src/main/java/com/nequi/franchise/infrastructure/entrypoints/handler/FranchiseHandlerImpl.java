package com.nequi.franchise.infrastructure.entrypoints.handler;

import com.nequi.franchise.domain.api.FranchiseServicePort;
import com.nequi.franchise.domain.enums.TechnicalMessage;
import com.nequi.franchise.domain.exceptions.BusinessException;
import com.nequi.franchise.domain.exceptions.TechnicalException;
import com.nequi.franchise.infrastructure.entrypoints.dto.CreateFranchiseRequest;
import com.nequi.franchise.infrastructure.entrypoints.dto.FranchiseDTO;
import com.nequi.franchise.infrastructure.entrypoints.dto.UpdateFranchiseNameRequest;
import com.nequi.franchise.infrastructure.entrypoints.mapper.FranchiseMapper;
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
import static com.nequi.franchise.infrastructure.entrypoints.util.Constants.FRANCHISE_ERROR;

@Component
@RequiredArgsConstructor
@Slf4j
public class FranchiseHandlerImpl {

	private final FranchiseServicePort franchiseServicePort;
	private final FranchiseMapper franchiseMapper;

	public Mono<ServerResponse> createFranchise(ServerRequest request) {
		String messageId = getMessageId(request);
		return request.bodyToMono(CreateFranchiseRequest.class)
				.flatMap(req -> franchiseServicePort.createFranchise(req.getName())
						.doOnSuccess(franchise -> log.info("Franchise created successfully with messageId: {}", messageId))
				)
				.map(franchiseMapper::franchiseToDTO)
				.flatMap(franchiseDTO -> ServerResponse
						.status(HttpStatus.CREATED)
						.bodyValue(franchiseDTO))
				.contextWrite(Context.of(X_MESSAGE_ID, messageId))
				.doOnError(ex -> log.error(FRANCHISE_ERROR, ex))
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

	public Mono<ServerResponse> updateFranchiseName(ServerRequest request) {
		String franchiseId = request.pathVariable("franchiseId");
		String messageId = getMessageId(request);
		
		return request.bodyToMono(UpdateFranchiseNameRequest.class)
				.flatMap(req -> franchiseServicePort.updateFranchiseName(franchiseId, req.getName())
						.doOnSuccess(franchise -> log.info("Franchise name updated successfully with messageId: {}", messageId))
				)
				.map(franchiseMapper::franchiseToDTO)
				.flatMap(franchiseDTO -> ServerResponse.ok().bodyValue(franchiseDTO))
				.contextWrite(Context.of(X_MESSAGE_ID, messageId))
				.doOnError(ex -> log.error(FRANCHISE_ERROR, ex))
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

	public Mono<ServerResponse> getTopStockProducts(ServerRequest request) {
		String franchiseId = request.pathVariable("franchiseId");
		String messageId = getMessageId(request);
		
		return franchiseServicePort.getTopStockProductsByFranchise(franchiseId)
				.map(franchiseMapper::topStockProductToDTO)
				.collectList()
				.flatMap(topStockProducts -> ServerResponse.ok().bodyValue(topStockProducts))
				.contextWrite(Context.of(X_MESSAGE_ID, messageId))
				.doOnError(ex -> log.error(FRANCHISE_ERROR, ex))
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
