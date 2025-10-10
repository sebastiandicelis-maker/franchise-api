package com.nequi.franchise.infrastructure.entrypoints.handler;

import com.nequi.franchise.domain.api.BranchServicePort;
import com.nequi.franchise.domain.enums.TechnicalMessage;
import com.nequi.franchise.domain.exceptions.BusinessException;
import com.nequi.franchise.domain.exceptions.TechnicalException;
import com.nequi.franchise.infrastructure.entrypoints.dto.BranchDTO;
import com.nequi.franchise.infrastructure.entrypoints.dto.CreateBranchRequest;
import com.nequi.franchise.infrastructure.entrypoints.dto.UpdateBranchNameRequest;
import com.nequi.franchise.infrastructure.entrypoints.mapper.BranchMapper;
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
import static com.nequi.franchise.infrastructure.entrypoints.util.Constants.BRANCH_ERROR;

@Component
@RequiredArgsConstructor
@Slf4j
public class BranchHandlerImpl {

	private final BranchServicePort branchServicePort;
	private final BranchMapper branchMapper;

	public Mono<ServerResponse> addBranchToFranchise(ServerRequest request) {
		String franchiseId = request.pathVariable("franchiseId");
		String messageId = getMessageId(request);
		
		return request.bodyToMono(CreateBranchRequest.class)
				.flatMap(req -> branchServicePort.addBranchToFranchise(franchiseId, req.getName())
						.doOnSuccess(branch -> log.info("Branch added successfully with messageId: {}", messageId))
				)
				.map(branchMapper::branchToDTO)
				.flatMap(branchDTO -> ServerResponse
						.status(HttpStatus.CREATED)
						.bodyValue(branchDTO))
				.contextWrite(Context.of(X_MESSAGE_ID, messageId))
				.doOnError(ex -> log.error(BRANCH_ERROR, ex))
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

	public Mono<ServerResponse> updateBranchName(ServerRequest request) {
		String franchiseId = request.pathVariable("franchiseId");
		String branchId = request.pathVariable("branchId");
		String messageId = getMessageId(request);
		
		return request.bodyToMono(UpdateBranchNameRequest.class)
				.flatMap(req -> branchServicePort.updateBranchName(branchId, req.getName())
						.doOnSuccess(branch -> log.info("Branch name updated successfully with messageId: {}", messageId))
				)
				.map(branchMapper::branchToDTO)
				.flatMap(branchDTO -> ServerResponse.ok().bodyValue(branchDTO))
				.contextWrite(Context.of(X_MESSAGE_ID, messageId))
				.doOnError(ex -> log.error(BRANCH_ERROR, ex))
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

	public Mono<ServerResponse> getBranchById(ServerRequest request) {
		String branchId = request.pathVariable("branchId");
		String messageId = getMessageId(request);
		
		return branchServicePort.getBranchById(branchId)
				.map(branchMapper::branchToDTO)
				.flatMap(branchDTO -> ServerResponse.ok().bodyValue(branchDTO))
				.contextWrite(Context.of(X_MESSAGE_ID, messageId))
				.doOnError(ex -> log.error(BRANCH_ERROR, ex))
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
