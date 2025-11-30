package co.com.bancolombia.api.account;

import co.com.bancolombia.api.model.account.AccountRequest;
import co.com.bancolombia.model.account.Account;
import co.com.bancolombia.model.exception.AccountNotFoundException;
import co.com.bancolombia.model.exception.DuplicateAccountException;
import co.com.bancolombia.usecase.account.AccountUseCase;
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
class AccountHandlerTest {

    @Mock
    private AccountUseCase accountUseCase;

    @Mock
    private Validator validator;

    @InjectMocks
    private AccountHandler accountHandler;

    private Account account;
    private AccountRequest accountRequest;
    private ServerRequest serverRequest;

    @BeforeEach
    void setUp() {
        account = Account.builder()
                .id(UUID.randomUUID())
                .accountNumber("1234567890")
                .holder("Juan Pérez")
                .balance(BigDecimal.ZERO)
                .createdAt(LocalDateTime.now())
                .active(true)
                .build();

        accountRequest = AccountRequest.builder()
                .accountNumber("1234567890")
                .holder("Juan Pérez")
                .build();

        serverRequest = mock(ServerRequest.class);
    }

    @Test
    void createAccountSuccess() {
        when(serverRequest.bodyToMono(AccountRequest.class)).thenReturn(Mono.just(accountRequest));
        when(validator.validate(any())).thenReturn(Collections.emptySet());
        when(accountUseCase.createAccount(any(Account.class))).thenReturn(Mono.just(account));

        StepVerifier.create(accountHandler.createAccount(serverRequest))
                .expectNextMatches(response -> response.statusCode().value() == 201)
                .verifyComplete();
    }

    @Test
    void createAccountValidationError() {
        accountRequest.setAccountNumber(null);
        when(serverRequest.bodyToMono(AccountRequest.class)).thenReturn(Mono.just(accountRequest));
        when(validator.validate(any())).thenReturn(Collections.singleton(mock(jakarta.validation.ConstraintViolation.class)));

        StepVerifier.create(accountHandler.createAccount(serverRequest))
                .expectNextMatches(response -> response.statusCode().value() == 400)
                .verifyComplete();
    }

    @Test
    void createAccountDuplicateAccount() {
        when(serverRequest.bodyToMono(AccountRequest.class)).thenReturn(Mono.just(accountRequest));
        when(validator.validate(any())).thenReturn(Collections.emptySet());
        when(accountUseCase.createAccount(any(Account.class)))
                .thenReturn(Mono.error(new DuplicateAccountException("Cuenta duplicada")));

        StepVerifier.create(accountHandler.createAccount(serverRequest))
                .expectNextMatches(response -> response.statusCode().value() == 409)
                .verifyComplete();
    }

    @Test
    void listAccountsSuccess() {
        when(accountUseCase.listAccounts()).thenReturn(Flux.just(account));

        StepVerifier.create(accountHandler.listAccounts(serverRequest))
                .expectNextMatches(response -> response.statusCode().value() == 200)
                .verifyComplete();
    }

    @Test
    void getBalanceByAccountNumberSuccess() {
        when(serverRequest.pathVariable("accountNumber")).thenReturn("1234567890");
        when(accountUseCase.getBalanceByAccountNumber(anyString())).thenReturn(Mono.just(BigDecimal.ZERO));

        StepVerifier.create(accountHandler.getBalanceByAccountNumber(serverRequest))
                .expectNextMatches(response -> response.statusCode().value() == 200)
                .verifyComplete();
    }

    @Test
    void getBalanceByAccountNumberNotFound() {
        when(serverRequest.pathVariable("accountNumber")).thenReturn("1234567890");
        when(accountUseCase.getBalanceByAccountNumber(anyString()))
                .thenReturn(Mono.error(new AccountNotFoundException("Cuenta no encontrada")));

        StepVerifier.create(accountHandler.getBalanceByAccountNumber(serverRequest))
                .expectNextMatches(response -> response.statusCode().value() == 404)
                .verifyComplete();
    }
}
