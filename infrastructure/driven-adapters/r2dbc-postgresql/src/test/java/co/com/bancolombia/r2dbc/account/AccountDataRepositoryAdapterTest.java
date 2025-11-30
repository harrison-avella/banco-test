package co.com.bancolombia.r2dbc.account;

import co.com.bancolombia.model.account.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reactivecommons.utils.ObjectMapper;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountDataRepositoryAdapterTest {

    @Mock
    private AccountDataRepository repository;

    @Mock
    private ObjectMapper mapper;

    @InjectMocks
    private AccountDataRepositoryAdapter adapter;

    private Account account;
    private AccountData accountData;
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

        accountData = new AccountData();
        accountData.setId(accountId);
        accountData.setAccountNumber("1234567890");
        accountData.setHolder("Juan Pérez");
        accountData.setBalance(BigDecimal.ZERO);
        accountData.setCreatedAt(LocalDateTime.now());
        accountData.setActive(true);
    }

    @Test
    void findByAccountNumberSuccess() {
        when(repository.findByAccountNumber("1234567890")).thenReturn(Mono.just(accountData));
        when(mapper.map(accountData, Account.class)).thenReturn(account);

        StepVerifier.create(adapter.findByAccountNumber("1234567890"))
                .expectNext(account)
                .verifyComplete();
    }

    @Test
    void findByAccountNumberNotFound() {
        when(repository.findByAccountNumber("1234567890")).thenReturn(Mono.empty());

        StepVerifier.create(adapter.findByAccountNumber("1234567890"))
                .verifyComplete();
    }

    @Test
    void findByIdSuccess() {
        when(repository.findById(accountId)).thenReturn(Mono.just(accountData));
        when(mapper.mapBuilder(eq(accountData), eq(Account.AccountBuilder.class)))
                .thenReturn(Account.builder()
                        .id(accountId)
                        .accountNumber("1234567890")
                        .holder("Juan Pérez")
                        .balance(BigDecimal.ZERO)
                        .createdAt(LocalDateTime.now())
                        .active(true));

        StepVerifier.create(adapter.findById(accountId))
                .expectNextMatches(acc -> acc.getAccountNumber().equals("1234567890"))
                .verifyComplete();
    }

    @Test
    void findAllSuccess() {
        when(repository.findAll()).thenReturn(Flux.just(accountData));
        when(mapper.mapBuilder(eq(accountData), eq(Account.AccountBuilder.class)))
                .thenReturn(Account.builder()
                        .id(accountId)
                        .accountNumber("1234567890")
                        .holder("Juan Pérez")
                        .balance(BigDecimal.ZERO)
                        .createdAt(LocalDateTime.now())
                        .active(true));

        StepVerifier.create(adapter.findAll())
                .expectNextMatches(acc -> acc.getAccountNumber().equals("1234567890"))
                .verifyComplete();
    }

    @Test
    void saveSuccess() {
        when(mapper.map(account, AccountData.class)).thenReturn(accountData);
        when(repository.save(any(AccountData.class))).thenReturn(Mono.just(accountData));
        when(mapper.mapBuilder(eq(accountData), eq(Account.AccountBuilder.class)))
                .thenReturn(Account.builder()
                        .id(accountId)
                        .accountNumber("1234567890")
                        .holder("Juan Pérez")
                        .balance(BigDecimal.ZERO)
                        .createdAt(LocalDateTime.now())
                        .active(true));

        StepVerifier.create(adapter.save(account))
                .expectNextMatches(acc -> acc.getAccountNumber().equals("1234567890"))
                .verifyComplete();
    }
}
