package com.nequi.franchise.infrastructure.web.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Error response structure")
public class ErrorResponse {
    
    @Schema(description = "Timestamp when the error occurred", example = "2024-01-01T10:00:00")
    private LocalDateTime timestamp;
    
    @Schema(description = "HTTP status code", example = "400")
    private Integer status;
    
    @Schema(description = "HTTP status text", example = "Bad Request")
    private String error;
    
    @Schema(description = "Error message", example = "Validation failed")
    private String message;
    
    @Schema(description = "Request path where the error occurred", example = "/api/v1/franchises")
    private String path;
    
    @Schema(description = "Detailed error information")
    private List<ErrorDetail> details;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Detailed error information")
    public static class ErrorDetail {
        
        @Schema(description = "Field name where the error occurred", example = "name")
        private String field;
        
        @Schema(description = "Detailed error message", example = "Name cannot be empty")
        private String message;
        
        @Schema(description = "Rejected value", example = "")
        private Object rejectedValue;
    }
}
