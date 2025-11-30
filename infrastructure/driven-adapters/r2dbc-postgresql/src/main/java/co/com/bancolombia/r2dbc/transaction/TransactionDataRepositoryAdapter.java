package co.com.bancolombia.r2dbc.transaction;

import co.com.bancolombia.model.transaction.Transaction;
import co.com.bancolombia.model.transaction.gateway.TransactionRepository;
import co.com.bancolombia.r2dbc.helper.ReactiveAdapterOperations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public class TransactionDataRepositoryAdapter extends ReactiveAdapterOperations<
        Transaction, TransactionData, UUID, TransactionDataRepository>
        implements TransactionRepository {

    public TransactionDataRepositoryAdapter(TransactionDataRepository repository, ObjectMapper mapper) {
        super(repository, mapper, d -> mapper.mapBuilder(d, Transaction.TransactionBuilder.class).build());
    }

    @Override
    public Flux<Transaction> findByAccountId(UUID accountId) {
        return repository.findByAccountId(accountId).flatMap(obj -> Mono.just(mapper.map(obj, Transaction.class)));
    }
}
