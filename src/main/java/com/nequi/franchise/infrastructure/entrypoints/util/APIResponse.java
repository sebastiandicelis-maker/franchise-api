package com.nequi.franchise.infrastructure.entrypoints.util;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class APIResponse {
	
	private String code;
	private String message;
	private String identifier;
	private String date;
	private List<ErrorDTO> errors;
}
