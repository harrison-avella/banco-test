package co.com.bancolombia.usecase.transaction;

import co.com.bancolombia.model.account.Account;
import co.com.bancolombia.model.account.gateway.AccountRepository;
import co.com.bancolombia.model.exception.AccountNotFoundException;
import co.com.bancolombia.model.exception.InsufficientBalanceException;
import co.com.bancolombia.model.transaction.Transaction;
import co.com.bancolombia.model.transaction.TransactionType;
import co.com.bancolombia.model.transaction.gateway.TransactionRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionUseCaseTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionUseCase transactionUseCase;

    private Account account;
    private Transaction transaction;
    private UUID accountId;

    @BeforeEach
    void setUp() {
        accountId = UUID.randomUUID();
        account = Account.builder()
                .id(accountId)
                .accountNumber("1234567890")
                .holder("Juan Pérez")
                .balance(new BigDecimal("1000"))
                .createdAt(LocalDateTime.now())
                .active(true)
                .build();

        transaction = Transaction.builder()
                .id(UUID.randomUUID())
                .accountId(accountId)
                .type(TransactionType.DEPOSIT)
                .amount(new BigDecimal("500"))
                .previousBalance(new BigDecimal("1000"))
                .newBalance(new BigDecimal("1500"))
                .occurredAt(LocalDateTime.now())
                .build();
    }

    @Test
    void depositByAccountNumberSuccess() {
        when(accountRepository.findByAccountNumber("1234567890")).thenReturn(Mono.just(account));
        when(accountRepository.findById(accountId)).thenReturn(Mono.just(account));
        when(accountRepository.save(any(Account.class))).thenReturn(Mono.just(account));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(transactionUseCase.depositByAccountNumber("1234567890", new BigDecimal("500")))
                .expectNextMatches(tx -> tx.getType() == TransactionType.DEPOSIT)
                .verifyComplete();
    }

    @Test
    void depositByAccountNumberAccountNotFound() {
        when(accountRepository.findByAccountNumber("1234567890")).thenReturn(Mono.empty());

        StepVerifier.create(transactionUseCase.depositByAccountNumber("1234567890", new BigDecimal("500")))
                .expectError(AccountNotFoundException.class)
                .verify();
    }

    @Test
    void withdrawByAccountNumberSuccess() {
        when(accountRepository.findByAccountNumber("1234567890")).thenReturn(Mono.just(account));
        when(accountRepository.findById(accountId)).thenReturn(Mono.just(account));
        when(accountRepository.save(any(Account.class))).thenReturn(Mono.just(account));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(transactionUseCase.withdrawByAccountNumber("1234567890", new BigDecimal("200")))
                .expectNextMatches(tx -> tx.getType() == TransactionType.WITHDRAWAL)
                .verifyComplete();
    }

    @Test
    void withdrawByAccountNumberAccountNotFound() {
        when(accountRepository.findByAccountNumber("1234567890")).thenReturn(Mono.empty());

        StepVerifier.create(transactionUseCase.withdrawByAccountNumber("1234567890", new BigDecimal("200")))
                .expectError(AccountNotFoundException.class)
                .verify();
    }

    @Test
    void depositSuccess() {
        when(accountRepository.findById(accountId)).thenReturn(Mono.just(account));
        when(accountRepository.save(any(Account.class))).thenReturn(Mono.just(account));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(transactionUseCase.deposit(accountId, new BigDecimal("500")))
                .expectNextMatches(tx -> tx.getAmount().equals(new BigDecimal("500")))
                .verifyComplete();
    }

    @Test
    void depositAccountNotFound() {
        when(accountRepository.findById(accountId)).thenReturn(Mono.empty());

        StepVerifier.create(transactionUseCase.deposit(accountId, new BigDecimal("500")))
                .expectError(AccountNotFoundException.class)
                .verify();
    }

    @Test
    void withdrawSuccess() {
        when(accountRepository.findById(accountId)).thenReturn(Mono.just(account));
        when(accountRepository.save(any(Account.class))).thenReturn(Mono.just(account));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(transactionUseCase.withdraw(accountId, new BigDecimal("200")))
                .expectNextMatches(tx -> tx.getAmount().equals(new BigDecimal("200")))
                .verifyComplete();
    }

    @Test
    void withdrawInsufficientBalance() {
        when(accountRepository.findById(accountId)).thenReturn(Mono.just(account));

        StepVerifier.create(transactionUseCase.withdraw(accountId, new BigDecimal("2000")))
                .expectError(InsufficientBalanceException.class)
                .verify();
    }

    @Test
    void withdrawAccountNotFound() {
        when(accountRepository.findById(accountId)).thenReturn(Mono.empty());

        StepVerifier.create(transactionUseCase.withdraw(accountId, new BigDecimal("200")))
                .expectError(AccountNotFoundException.class)
                .verify();
    }



    @Test
    void getTransactionHistoryByAccountNumberSuccess() {
        when(accountRepository.findByAccountNumber("1234567890")).thenReturn(Mono.just(account));
        when(transactionRepository.findByAccountId(accountId)).thenReturn(Flux.just(transaction));

        StepVerifier.create(transactionUseCase.getTransactionHistoryByAccountNumber("1234567890"))
                .expectNext(transaction)
                .verifyComplete();
    }

    @Test
    void getTransactionHistoryByAccountNumberAccountNotFound() {
        when(accountRepository.findByAccountNumber("1234567890")).thenReturn(Mono.empty());

        StepVerifier.create(transactionUseCase.getTransactionHistoryByAccountNumber("1234567890"))
                .expectError(AccountNotFoundException.class)
                .verify();
    }
}
