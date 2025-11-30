package co.com.bancolombia.api.error;

import co.com.bancolombia.api.model.error.ErrorResponse;
import co.com.bancolombia.model.exception.AccountNotFoundException;
import co.com.bancolombia.model.exception.DuplicateAccountException;
import co.com.bancolombia.model.exception.InsufficientBalanceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Slf4j
public class ErrorHandler {

    public static Mono<ServerResponse> handleError(Throwable error) {
        if (error instanceof AccountNotFoundException || 
            error instanceof InsufficientBalanceException || 
            error instanceof DuplicateAccountException ||
            error instanceof IllegalArgumentException) {
            log.warn("Business/Validation error: {}", error.getMessage());
        } else {
            log.error("Unexpected error: {}", error.getMessage(), error);
        }
        
        if (error instanceof AccountNotFoundException) {
            return buildErrorResponse(error.getMessage(), HttpStatus.NOT_FOUND);
        } else if (error instanceof InsufficientBalanceException) {
            return buildErrorResponse(error.getMessage(), HttpStatus.BAD_REQUEST);
        } else if (error instanceof DuplicateAccountException) {
            return buildErrorResponse(error.getMessage(), HttpStatus.CONFLICT);
        } else if (error instanceof IllegalArgumentException) {
            return buildErrorResponse(error.getMessage(), HttpStatus.BAD_REQUEST);
        } else {
            return buildErrorResponse("Error interno del servidor: " + error.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private static Mono<ServerResponse> buildErrorResponse(String message, HttpStatus status) {
        ErrorResponse errorResponse = ErrorResponse.builder()
                .message(message)
                .status(status.value())
                .timestamp(LocalDateTime.now())
                .build();
        return ServerResponse.status(status).bodyValue(errorResponse);
    }
}
