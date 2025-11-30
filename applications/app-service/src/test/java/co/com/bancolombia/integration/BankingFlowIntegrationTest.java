package co.com.bancolombia.integration;

import co.com.bancolombia.api.model.account.AccountRequest;
import co.com.bancolombia.api.model.account.BalanceResponse;
import co.com.bancolombia.api.model.transaction.TransactionRequest;
import co.com.bancolombia.api.model.transaction.TransactionResponse;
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
class BankingFlowIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void completeAccountLifecycle() {
        String accountNumber = "FLOW" + System.currentTimeMillis();

        AccountRequest accountRequest = AccountRequest.builder()
                .accountNumber(accountNumber)
                .holder("Flow Test User")
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(accountRequest)
                .exchange()
                .expectStatus().isCreated();

        webTestClient.get()
                .uri("/api/v1/accounts/{accountNumber}/balance", accountNumber)
                .exchange()
                .expectStatus().isOk()
                .expectBody(BalanceResponse.class)
                .value(response -> assertThat(response.getBalance()).isEqualByComparingTo(BigDecimal.ZERO));

        TransactionRequest deposit1 = TransactionRequest.builder()
                .amount(new BigDecimal("1000.00"))
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts/{accountNumber}/deposit", accountNumber)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(deposit1)
                .exchange()
                .expectStatus().isCreated();

        TransactionRequest deposit2 = TransactionRequest.builder()
                .amount(new BigDecimal("500.00"))
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts/{accountNumber}/deposit", accountNumber)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(deposit2)
                .exchange()
                .expectStatus().isCreated();

        webTestClient.get()
                .uri("/api/v1/accounts/{accountNumber}/balance", accountNumber)
                .exchange()
                .expectStatus().isOk()
                .expectBody(BalanceResponse.class)
                .value(response -> assertThat(response.getBalance()).isEqualByComparingTo(new BigDecimal("1500.00")));

        TransactionRequest withdraw = TransactionRequest.builder()
                .amount(new BigDecimal("700.00"))
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts/{accountNumber}/withdraw", accountNumber)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(withdraw)
                .exchange()
                .expectStatus().isCreated();

        webTestClient.get()
                .uri("/api/v1/accounts/{accountNumber}/balance", accountNumber)
                .exchange()
                .expectStatus().isOk()
                .expectBody(BalanceResponse.class)
                .value(response -> assertThat(response.getBalance()).isEqualByComparingTo(new BigDecimal("800.00")));

        webTestClient.get()
                .uri("/api/v1/accounts/{accountNumber}/transactions", accountNumber)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(TransactionResponse.class)
                .value(transactions -> {
                    assertThat(transactions).hasSize(3);
                    assertThat(transactions.get(0).getType()).isEqualTo("DEPOSIT");
                    assertThat(transactions.get(1).getType()).isEqualTo("DEPOSIT");
                    assertThat(transactions.get(2).getType()).isEqualTo("WITHDRAWAL");
                });
    }

    @Test
    void multipleAccountsIndependentBalances() {
        String account1 = "ACC1_" + System.currentTimeMillis();
        String account2 = "ACC2_" + System.currentTimeMillis();

        AccountRequest request1 = AccountRequest.builder()
                .accountNumber(account1)
                .holder("User 1")
                .build();

        AccountRequest request2 = AccountRequest.builder()
                .accountNumber(account2)
                .holder("User 2")
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request1)
                .exchange()
                .expectStatus().isCreated();

        webTestClient.post()
                .uri("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request2)
                .exchange()
                .expectStatus().isCreated();

        TransactionRequest deposit1 = TransactionRequest.builder()
                .amount(new BigDecimal("1000.00"))
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts/{accountNumber}/deposit", account1)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(deposit1)
                .exchange()
                .expectStatus().isCreated();

        TransactionRequest deposit2 = TransactionRequest.builder()
                .amount(new BigDecimal("2000.00"))
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts/{accountNumber}/deposit", account2)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(deposit2)
                .exchange()
                .expectStatus().isCreated();

        webTestClient.get()
                .uri("/api/v1/accounts/{accountNumber}/balance", account1)
                .exchange()
                .expectStatus().isOk()
                .expectBody(BalanceResponse.class)
                .value(response -> assertThat(response.getBalance()).isEqualByComparingTo(new BigDecimal("1000.00")));

        webTestClient.get()
                .uri("/api/v1/accounts/{accountNumber}/balance", account2)
                .exchange()
                .expectStatus().isOk()
                .expectBody(BalanceResponse.class)
                .value(response -> assertThat(response.getBalance()).isEqualByComparingTo(new BigDecimal("2000.00")));
    }
}
