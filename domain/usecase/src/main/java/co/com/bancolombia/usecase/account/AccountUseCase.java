package co.com.bancolombia.usecase.account;

import co.com.bancolombia.model.account.Account;
import co.com.bancolombia.model.account.gateway.AccountRepository;
import co.com.bancolombia.model.exception.AccountNotFoundException;
import co.com.bancolombia.model.exception.DuplicateAccountException;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@RequiredArgsConstructor
public class AccountUseCase {
    private final AccountRepository accountRepository;

    public Mono<Account> createAccount(Account account) {
        return accountRepository.findByAccountNumber(account.getAccountNumber())
                .flatMap(exists -> Mono.error(new DuplicateAccountException("El numero de cuenta ya existe: " + account.getAccountNumber())))
                .switchIfEmpty(Mono.defer(() -> {
                    account.setBalance(BigDecimal.ZERO);
                    account.setCreatedAt(LocalDateTime.now());
                    account.setActive(true);
                    return accountRepository.save(account);
                }))
                .cast(Account.class);
    }

    public Mono<Account> findAccountById(UUID id) {
        return accountRepository.findById(id)
                .switchIfEmpty(Mono.error(new AccountNotFoundException("No existe cuenta con el id: " + id)));
    }

    public Mono<Account> findAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .switchIfEmpty(Mono.error(new AccountNotFoundException("No existe cuenta con el numero: " + accountNumber)));
    }

    public Mono<BigDecimal> getBalanceByAccountNumber(String accountNumber) {
        return findAccountByNumber(accountNumber)
                .map(Account::getBalance);
    }

    public Mono<BigDecimal> getBalance(UUID id) {
        return findAccountById(id)
                .map(Account::getBalance);
    }

    public Flux<Account> listAccounts() {
        return accountRepository.findAll();
    }
}
