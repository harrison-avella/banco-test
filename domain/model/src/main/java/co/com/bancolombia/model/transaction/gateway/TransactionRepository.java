package co.com.bancolombia.model.transaction.gateway;

import co.com.bancolombia.model.transaction.Transaction;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface TransactionRepository {
    Mono<Transaction> save(Transaction transaction);

    Flux<Transaction> findByAccountId(UUID accountId);
}
