package co.com.bancolombia.r2dbc.account;

import co.com.bancolombia.model.account.Account;
import co.com.bancolombia.model.account.gateway.AccountRepository;
import co.com.bancolombia.r2dbc.helper.ReactiveAdapterOperations;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public class AccountDataRepositoryAdapter extends
        ReactiveAdapterOperations<Account, AccountData, UUID, AccountDataRepository>
    implements AccountRepository {


    public AccountDataRepositoryAdapter(AccountDataRepository repository, ObjectMapper mapper) {
        super(repository, mapper, d -> mapper.mapBuilder(d, Account.AccountBuilder.class).build());
    }

    @Override
    public Mono<Account> findByAccountNumber(String accountNumber) {
        return repository.findByAccountNumber(accountNumber)
                .flatMap(obj -> Mono.just(mapper.map(obj, Account.class)));
    }


}
