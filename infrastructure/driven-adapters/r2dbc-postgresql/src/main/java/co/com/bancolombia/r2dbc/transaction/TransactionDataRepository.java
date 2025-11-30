package co.com.bancolombia.r2dbc.transaction;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

import java.util.UUID;

public interface TransactionDataRepository extends ReactiveCrudRepository<TransactionData, UUID> {
    Flux<TransactionData> findByAccountId(UUID accountId);

}
