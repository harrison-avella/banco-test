package co.com.bancolombia.r2dbc.transaction;

import co.com.bancolombia.model.transaction.Transaction;
import co.com.bancolombia.model.transaction.TransactionType;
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
class TransactionDataRepositoryAdapterTest {

    @Mock
    private TransactionDataRepository repository;

    @Mock
    private ObjectMapper mapper;

    @InjectMocks
    private TransactionDataRepositoryAdapter adapter;

    private Transaction transaction;
    private TransactionData transactionData;
    private UUID transactionId;
    private UUID accountId;

    @BeforeEach
    void setUp() {
        transactionId = UUID.randomUUID();
        accountId = UUID.randomUUID();

        transaction = Transaction.builder()
                .id(transactionId)
                .accountId(accountId)
                .type(TransactionType.DEPOSIT)
                .amount(new BigDecimal("500"))
                .previousBalance(new BigDecimal("1000"))
                .newBalance(new BigDecimal("1500"))
                .occurredAt(LocalDateTime.now())
                .build();

        transactionData = new TransactionData();
        transactionData.setId(transactionId);
        transactionData.setAccountId(accountId);
        transactionData.setType("DEPOSIT");
        transactionData.setAmount(new BigDecimal("500"));
        transactionData.setPreviousBalance(new BigDecimal("1000"));
        transactionData.setNewBalance(new BigDecimal("1500"));
        transactionData.setOccurredAt(LocalDateTime.now());
    }

    @Test
    void findByAccountIdSuccess() {
        when(repository.findByAccountId(accountId)).thenReturn(Flux.just(transactionData));
        when(mapper.map(transactionData, Transaction.class)).thenReturn(transaction);

        StepVerifier.create(adapter.findByAccountId(accountId))
                .expectNext(transaction)
                .verifyComplete();
    }

    @Test
    void findByAccountIdEmpty() {
        when(repository.findByAccountId(accountId)).thenReturn(Flux.empty());

        StepVerifier.create(adapter.findByAccountId(accountId))
                .verifyComplete();
    }

    @Test
    void findByIdSuccess() {
        when(repository.findById(transactionId)).thenReturn(Mono.just(transactionData));
        when(mapper.mapBuilder(eq(transactionData), eq(Transaction.TransactionBuilder.class)))
                .thenReturn(Transaction.builder()
                        .id(transactionId)
                        .accountId(accountId)
                        .type(TransactionType.DEPOSIT)
                        .amount(new BigDecimal("500"))
                        .previousBalance(new BigDecimal("1000"))
                        .newBalance(new BigDecimal("1500"))
                        .occurredAt(LocalDateTime.now()));

        StepVerifier.create(adapter.findById(transactionId))
                .expectNextMatches(tx -> tx.getAmount().equals(new BigDecimal("500")))
                .verifyComplete();
    }

    @Test
    void saveSuccess() {
        when(mapper.map(transaction, TransactionData.class)).thenReturn(transactionData);
        when(repository.save(any(TransactionData.class))).thenReturn(Mono.just(transactionData));
        when(mapper.mapBuilder(eq(transactionData), eq(Transaction.TransactionBuilder.class)))
                .thenReturn(Transaction.builder()
                        .id(transactionId)
                        .accountId(accountId)
                        .type(TransactionType.DEPOSIT)
                        .amount(new BigDecimal("500"))
                        .previousBalance(new BigDecimal("1000"))
                        .newBalance(new BigDecimal("1500"))
                        .occurredAt(LocalDateTime.now()));

        StepVerifier.create(adapter.save(transaction))
                .expectNextMatches(tx -> tx.getType() == TransactionType.DEPOSIT)
                .verifyComplete();
    }
}
