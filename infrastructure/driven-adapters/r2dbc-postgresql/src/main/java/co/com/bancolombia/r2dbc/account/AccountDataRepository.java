package co.com.bancolombia.r2dbc.account;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface AccountDataRepository extends ReactiveCrudRepository<AccountData, UUID>{
    Mono<AccountData> findByAccountNumber(String accountNumber);
}
