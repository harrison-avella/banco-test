package co.com.bancolombia.integration;

import co.com.bancolombia.api.model.account.AccountRequest;
import co.com.bancolombia.api.model.transaction.TransactionRequest;
import co.com.bancolombia.api.model.transaction.TransactionResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "reactor.blockhound.enabled=false")
@ActiveProfiles("test")
class TransactionIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    private String testAccountNumber;

    @BeforeEach
    void setUp() {
        testAccountNumber = "TXN" + System.currentTimeMillis();
        
        AccountRequest accountRequest = AccountRequest.builder()
                .accountNumber(testAccountNumber)
                .holder("Transaction Test User")
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(accountRequest)
                .exchange()
                .expectStatus().isCreated();
    }

    @Test
    void depositSuccess() {
        TransactionRequest request = TransactionRequest.builder()
                .amount(new BigDecimal("500.00"))
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts/{accountNumber}/deposit", testAccountNumber)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(TransactionResponse.class)
                .value(response -> {
                    assertThat(response.getType()).isEqualTo("DEPOSIT");
                    assertThat(response.getAmount()).isEqualByComparingTo(new BigDecimal("500.00"));
                    assertThat(response.getPreviousBalance()).isEqualByComparingTo(BigDecimal.ZERO);
                    assertThat(response.getNewBalance()).isEqualByComparingTo(new BigDecimal("500.00"));
                });
    }

    @Test
    void withdrawSuccess() {
        TransactionRequest depositRequest = TransactionRequest.builder()
                .amount(new BigDecimal("1000.00"))
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts/{accountNumber}/deposit", testAccountNumber)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(depositRequest)
                .exchange()
                .expectStatus().isCreated();

        TransactionRequest withdrawRequest = TransactionRequest.builder()
                .amount(new BigDecimal("300.00"))
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts/{accountNumber}/withdraw", testAccountNumber)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(withdrawRequest)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(TransactionResponse.class)
                .value(response -> {
                    assertThat(response.getType()).isEqualTo("WITHDRAWAL");
                    assertThat(response.getAmount()).isEqualByComparingTo(new BigDecimal("300.00"));
                    assertThat(response.getPreviousBalance()).isEqualByComparingTo(new BigDecimal("1000.00"));
                    assertThat(response.getNewBalance()).isEqualByComparingTo(new BigDecimal("700.00"));
                });
    }

    @Test
    void withdrawInsufficientBalance() {
        TransactionRequest request = TransactionRequest.builder()
                .amount(new BigDecimal("1000.00"))
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts/{accountNumber}/withdraw", testAccountNumber)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void getTransactionHistorySuccess() {
        TransactionRequest depositRequest = TransactionRequest.builder()
                .amount(new BigDecimal("500.00"))
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts/{accountNumber}/deposit", testAccountNumber)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(depositRequest)
                .exchange()
                .expectStatus().isCreated();

        TransactionRequest withdrawRequest = TransactionRequest.builder()
                .amount(new BigDecimal("200.00"))
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts/{accountNumber}/withdraw", testAccountNumber)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(withdrawRequest)
                .exchange()
                .expectStatus().isCreated();

        webTestClient.get()
                .uri("/api/v1/accounts/{accountNumber}/transactions", testAccountNumber)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(TransactionResponse.class)
                .value(transactions -> {
                    assertThat(transactions).hasSize(2);
                    assertThat(transactions.get(0).getType()).isEqualTo("DEPOSIT");
                    assertThat(transactions.get(1).getType()).isEqualTo("WITHDRAWAL");
                });
    }

    @Test
    void depositAccountNotFound() {
        TransactionRequest request = TransactionRequest.builder()
                .amount(new BigDecimal("500.00"))
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts/{accountNumber}/deposit", "NONEXISTENT")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isNotFound();
    }
}
