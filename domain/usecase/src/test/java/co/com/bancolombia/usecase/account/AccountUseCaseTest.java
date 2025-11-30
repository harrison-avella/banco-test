package co.com.bancolombia.usecase.account;

import co.com.bancolombia.model.account.Account;
import co.com.bancolombia.model.account.gateway.AccountRepository;
import co.com.bancolombia.model.exception.AccountNotFoundException;
import co.com.bancolombia.model.exception.DuplicateAccountException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountUseCaseTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountUseCase accountUseCase;

    private Account account;
    private UUID accountId;

    @BeforeEach
    void setUp() {
        accountId = UUID.randomUUID();
        account = Account.builder()
                .id(accountId)
                .accountNumber("1234567890")
                .holder("Juan Pérez")
                .balance(BigDecimal.ZERO)
                .createdAt(LocalDateTime.now())
                .active(true)
                .build();
    }

    @Test
    void createAccountSuccess() {
        when(accountRepository.findByAccountNumber(anyString())).thenReturn(Mono.empty());
        when(accountRepository.save(any(Account.class))).thenReturn(Mono.just(account));

        StepVerifier.create(accountUseCase.createAccount(account))
                .expectNextMatches(acc -> acc.getBalance().equals(BigDecimal.ZERO) && acc.getActive())
                .verifyComplete();
    }

    @Test
    void createAccountDuplicateAccount() {
        when(accountRepository.findByAccountNumber(anyString())).thenReturn(Mono.just(account));

        StepVerifier.create(accountUseCase.createAccount(account))
                .expectError(DuplicateAccountException.class)
                .verify();
    }

    @Test
    void findAccountByIdSuccess() {
        when(accountRepository.findById(accountId)).thenReturn(Mono.just(account));

        StepVerifier.create(accountUseCase.findAccountById(accountId))
                .expectNext(account)
                .verifyComplete();
    }

    @Test
    void findAccountByIdNotFound() {
        when(accountRepository.findById(accountId)).thenReturn(Mono.empty());

        StepVerifier.create(accountUseCase.findAccountById(accountId))
                .expectError(AccountNotFoundException.class)
                .verify();
    }

    @Test
    void findAccountByNumberSuccess() {
        when(accountRepository.findByAccountNumber("1234567890")).thenReturn(Mono.just(account));

        StepVerifier.create(accountUseCase.findAccountByNumber("1234567890"))
                .expectNext(account)
                .verifyComplete();
    }

    @Test
    void findAccountByNumberNotFound() {
        when(accountRepository.findByAccountNumber("1234567890")).thenReturn(Mono.empty());

        StepVerifier.create(accountUseCase.findAccountByNumber("1234567890"))
                .expectError(AccountNotFoundException.class)
                .verify();
    }

    @Test
    void getBalanceByAccountNumberSuccess() {
        when(accountRepository.findByAccountNumber("1234567890")).thenReturn(Mono.just(account));

        StepVerifier.create(accountUseCase.getBalanceByAccountNumber("1234567890"))
                .expectNext(BigDecimal.ZERO)
                .verifyComplete();
    }

    @Test
    void getBalanceSuccess() {
        when(accountRepository.findById(accountId)).thenReturn(Mono.just(account));

        StepVerifier.create(accountUseCase.getBalance(accountId))
                .expectNext(BigDecimal.ZERO)
                .verifyComplete();
    }

    @Test
    void listAccountsSuccess() {
        when(accountRepository.findAll()).thenReturn(Flux.just(account));

        StepVerifier.create(accountUseCase.listAccounts())
                .expectNext(account)
                .verifyComplete();
    }
}
