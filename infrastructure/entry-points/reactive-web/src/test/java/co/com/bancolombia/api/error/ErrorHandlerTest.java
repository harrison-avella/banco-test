package co.com.bancolombia.api.error;

import co.com.bancolombia.model.exception.AccountNotFoundException;
import co.com.bancolombia.model.exception.DuplicateAccountException;
import co.com.bancolombia.model.exception.InsufficientBalanceException;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

class ErrorHandlerTest {

    @Test
    void handleErrorAccountNotFoundException() {
        StepVerifier.create(ErrorHandler.handleError(new AccountNotFoundException("Cuenta no encontrada")))
                .expectNextMatches(response -> response.statusCode().value() == 404)
                .verifyComplete();
    }

    @Test
    void handleErrorInsufficientBalanceException() {
        StepVerifier.create(ErrorHandler.handleError(new InsufficientBalanceException("Saldo insuficiente")))
                .expectNextMatches(response -> response.statusCode().value() == 400)
                .verifyComplete();
    }

    @Test
    void handleErrorDuplicateAccountException() {
        StepVerifier.create(ErrorHandler.handleError(new DuplicateAccountException("Cuenta duplicada")))
                .expectNextMatches(response -> response.statusCode().value() == 409)
                .verifyComplete();
    }

    @Test
    void handleErrorIllegalArgumentException() {
        StepVerifier.create(ErrorHandler.handleError(new IllegalArgumentException("Argumento inválido")))
                .expectNextMatches(response -> response.statusCode().value() == 400)
                .verifyComplete();
    }

    @Test
    void handleErrorGenericException() {
        StepVerifier.create(ErrorHandler.handleError(new RuntimeException("Error inesperado")))
                .expectNextMatches(response -> response.statusCode().value() == 500)
                .verifyComplete();
    }
}
