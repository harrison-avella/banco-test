package co.com.bancolombia.api.transaction;

import co.com.bancolombia.api.model.transaction.TransactionRequest;
import co.com.bancolombia.model.exception.AccountNotFoundException;
import co.com.bancolombia.model.exception.InsufficientBalanceException;
import co.com.bancolombia.model.transaction.Transaction;
import co.com.bancolombia.model.transaction.TransactionType;
import co.com.bancolombia.usecase.transaction.TransactionUseCase;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.server.ServerRequest;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionHandlerTest {

    @Mock
    private TransactionUseCase transactionUseCase;

    @Mock
    private Validator validator;

    @InjectMocks
    private TransactionHandler transactionHandler;

    private Transaction transaction;
    private TransactionRequest transactionRequest;
    private ServerRequest serverRequest;

    @BeforeEach
    void setUp() {
        transaction = Transaction.builder()
                .id(UUID.randomUUID())
                .accountId(UUID.randomUUID())
                .type(TransactionType.DEPOSIT)
                .amount(new BigDecimal("500"))
                .previousBalance(new BigDecimal("1000"))
                .newBalance(new BigDecimal("1500"))
                .occurredAt(LocalDateTime.now())
                .build();

        transactionRequest = TransactionRequest.builder()
                .amount(new BigDecimal("500"))
                .build();

        serverRequest = mock(ServerRequest.class);
    }

    @Test
    void depositByAccountNumberSuccess() {
        when(serverRequest.pathVariable("accountNumber")).thenReturn("1234567890");
        when(serverRequest.bodyToMono(TransactionRequest.class)).thenReturn(Mono.just(transactionRequest));
        when(validator.validate(any())).thenReturn(Collections.emptySet());
        when(transactionUseCase.depositByAccountNumber(anyString(), any(BigDecimal.class)))
                .thenReturn(Mono.just(transaction));

        StepVerifier.create(transactionHandler.depositByAccountNumber(serverRequest))
                .expectNextMatches(response -> response.statusCode().value() == 201)
                .verifyComplete();
    }

    @Test
    void depositByAccountNumberValidationError() {
        transactionRequest.setAmount(null);
        when(serverRequest.pathVariable("accountNumber")).thenReturn("1234567890");
        when(serverRequest.bodyToMono(TransactionRequest.class)).thenReturn(Mono.just(transactionRequest));
        when(validator.validate(any())).thenReturn(Collections.singleton(mock(jakarta.validation.ConstraintViolation.class)));

        StepVerifier.create(transactionHandler.depositByAccountNumber(serverRequest))
                .expectNextMatches(response -> response.statusCode().value() == 400)
                .verifyComplete();
    }

    @Test
    void depositByAccountNumberAccountNotFound() {
        when(serverRequest.pathVariable("accountNumber")).thenReturn("1234567890");
        when(serverRequest.bodyToMono(TransactionRequest.class)).thenReturn(Mono.just(transactionRequest));
        when(validator.validate(any())).thenReturn(Collections.emptySet());
        when(transactionUseCase.depositByAccountNumber(anyString(), any(BigDecimal.class)))
                .thenReturn(Mono.error(new AccountNotFoundException("Cuenta no encontrada")));

        StepVerifier.create(transactionHandler.depositByAccountNumber(serverRequest))
                .expectNextMatches(response -> response.statusCode().value() == 404)
                .verifyComplete();
    }

    @Test
    void withdrawByAccountNumberSuccess() {
        when(serverRequest.pathVariable("accountNumber")).thenReturn("1234567890");
        when(serverRequest.bodyToMono(TransactionRequest.class)).thenReturn(Mono.just(transactionRequest));
        when(validator.validate(any())).thenReturn(Collections.emptySet());
        when(transactionUseCase.withdrawByAccountNumber(anyString(), any(BigDecimal.class)))
                .thenReturn(Mono.just(transaction));

        StepVerifier.create(transactionHandler.withdrawByAccountNumber(serverRequest))
                .expectNextMatches(response -> response.statusCode().value() == 201)
                .verifyComplete();
    }

    @Test
    void withdrawByAccountNumberInsufficientBalance() {
        when(serverRequest.pathVariable("accountNumber")).thenReturn("1234567890");
        when(serverRequest.bodyToMono(TransactionRequest.class)).thenReturn(Mono.just(transactionRequest));
        when(validator.validate(any())).thenReturn(Collections.emptySet());
        when(transactionUseCase.withdrawByAccountNumber(anyString(), any(BigDecimal.class)))
                .thenReturn(Mono.error(new InsufficientBalanceException("Saldo insuficiente")));

        StepVerifier.create(transactionHandler.withdrawByAccountNumber(serverRequest))
                .expectNextMatches(response -> response.statusCode().value() == 400)
                .verifyComplete();
    }

    @Test
    void getTransactionHistoryByAccountNumberSuccess() {
        when(serverRequest.pathVariable("accountNumber")).thenReturn("1234567890");
        when(transactionUseCase.getTransactionHistoryByAccountNumber(anyString()))
                .thenReturn(Flux.just(transaction));

        StepVerifier.create(transactionHandler.getTransactionHistoryByAccountNumber(serverRequest))
                .expectNextMatches(response -> response.statusCode().value() == 200)
                .verifyComplete();
    }

    @Test
    void getTransactionHistoryByAccountNumberAccountNotFound() {
        when(serverRequest.pathVariable("accountNumber")).thenReturn("1234567890");
        when(transactionUseCase.getTransactionHistoryByAccountNumber(anyString()))
                .thenReturn(Flux.error(new AccountNotFoundException("Cuenta no encontrada")));

        StepVerifier.create(transactionHandler.getTransactionHistoryByAccountNumber(serverRequest))
                .expectNextMatches(response -> response.statusCode().value() == 404)
                .verifyComplete();
    }
}
