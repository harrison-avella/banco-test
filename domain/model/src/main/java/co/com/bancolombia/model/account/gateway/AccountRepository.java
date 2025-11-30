package co.com.bancolombia.model.account.gateway;

import co.com.bancolombia.model.account.Account;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface AccountRepository {
    Mono<Account> save(Account account);

    Mono<Account> findById(UUID id);

    Mono<Account> findByAccountNumber(String accountNumber);

    Flux<Account> findAll();

}
