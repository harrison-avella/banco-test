package co.com.bancolombia.usecase.transaction;

import co.com.bancolombia.model.account.gateway.AccountRepository;
import co.com.bancolombia.model.exception.AccountNotFoundException;
import co.com.bancolombia.model.exception.InsufficientBalanceException;
import co.com.bancolombia.model.transaction.Transaction;
import co.com.bancolombia.model.transaction.TransactionType;
import co.com.bancolombia.model.transaction.gateway.TransactionRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@RequiredArgsConstructor
public class TransactionUseCase {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public Mono<Transaction> depositByAccountNumber(String accountNumber, BigDecimal amount) {
        return accountRepository.findByAccountNumber(accountNumber)
                .switchIfEmpty(Mono.error(new AccountNotFoundException("Cuenta no encontrada: " + accountNumber)))
                .flatMap(account -> deposit(account.getId(), amount));
    }

    public Mono<Transaction> withdrawByAccountNumber(String accountNumber, BigDecimal amount) {
        return accountRepository.findByAccountNumber(accountNumber)
                .switchIfEmpty(Mono.error(new AccountNotFoundException("Cuenta no encontrada: " + accountNumber)))
                .flatMap(account -> withdraw(account.getId(), amount));
    }

    public Flux<Transaction> getTransactionHistoryByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .switchIfEmpty(Mono.error(new AccountNotFoundException("Cuenta no encontrada: " + accountNumber)))
                .flatMapMany(account -> transactionRepository.findByAccountId(account.getId()));
    }

    public Mono<Transaction> deposit(UUID accountId, BigDecimal amount) {
        return accountRepository.findById(accountId)
                .switchIfEmpty(Mono.error(new AccountNotFoundException("Cuenta no encontrada.")))
                .flatMap(account -> {
                    BigDecimal previousBalance = account.getBalance();
                    BigDecimal newBalance = previousBalance.add(amount);
                    account.setBalance(newBalance);

                    Transaction transaction = Transaction.builder()
                            .accountId(accountId)
                            .type(TransactionType.DEPOSIT)
                            .amount(amount)
                            .previousBalance(previousBalance)
                            .newBalance(newBalance)
                            .occurredAt(LocalDateTime.now())
                            .build();

                    return accountRepository.save(account)
                            .then(transactionRepository.save(transaction));
                });
    }

    public Mono<Transaction> withdraw(UUID accountId, BigDecimal amount) {
        return accountRepository.findById(accountId)
                .switchIfEmpty(Mono.error(new AccountNotFoundException("Cuenta no encontrada.")))
                .flatMap(account -> {
                    BigDecimal previousBalance = account.getBalance();
                    if (previousBalance.compareTo(amount) < 0) {
                        return Mono.error(new InsufficientBalanceException("Fondos insuficientes."));
                    }

                    BigDecimal newBalance = previousBalance.subtract(amount);
                    account.setBalance(newBalance);

                    Transaction transaction = Transaction.builder()
                            .accountId(accountId)
                            .type(TransactionType.WITHDRAWAL)
                            .amount(amount)
                            .previousBalance(previousBalance)
                            .newBalance(newBalance)
                            .occurredAt(LocalDateTime.now())
                            .build();

                    return accountRepository.save(account)
                            .then(transactionRepository.save(transaction));
                });
    }

}
