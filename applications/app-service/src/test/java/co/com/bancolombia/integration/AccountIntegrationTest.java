package co.com.bancolombia.integration;

import co.com.bancolombia.api.model.account.AccountRequest;
import co.com.bancolombia.api.model.account.AccountResponse;
import co.com.bancolombia.api.model.account.BalanceResponse;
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
class AccountIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    private String testAccountNumber;

    @BeforeEach
    void setUp() {
        testAccountNumber = "ACC" + System.currentTimeMillis();
    }

    @Test
    void createAccountSuccess() {
        AccountRequest request = AccountRequest.builder()
                .accountNumber(testAccountNumber)
                .holder("Integration Test User")
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(AccountResponse.class)
                .value(response -> {
                    assertThat(response.getAccountNumber()).isEqualTo(testAccountNumber);
                    assertThat(response.getHolder()).isEqualTo("Integration Test User");
                    assertThat(response.getBalance()).isEqualByComparingTo(BigDecimal.ZERO);
                    assertThat(response.getActive()).isTrue();
                });
    }

    @Test
    void createAccountDuplicateAccountNumber() {
        AccountRequest request = AccountRequest.builder()
                .accountNumber(testAccountNumber)
                .holder("Test User")
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated();

        webTestClient.post()
                .uri("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isEqualTo(409);
    }

    @Test
    void listAccountsSuccess() {
        AccountRequest request = AccountRequest.builder()
                .accountNumber(testAccountNumber)
                .holder("Test User")
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated();

        webTestClient.get()
                .uri("/api/v1/accounts")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(AccountResponse.class)
                .value(accounts -> assertThat(accounts).isNotEmpty());
    }

    @Test
    void getBalanceSuccess() {
        AccountRequest request = AccountRequest.builder()
                .accountNumber(testAccountNumber)
                .holder("Test User")
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated();

        webTestClient.get()
                .uri("/api/v1/accounts/{accountNumber}/balance", testAccountNumber)
                .exchange()
                .expectStatus().isOk()
                .expectBody(BalanceResponse.class)
                .value(response -> assertThat(response.getBalance()).isEqualByComparingTo(BigDecimal.ZERO));
    }

    @Test
    void getBalanceAccountNotFound() {
        webTestClient.get()
                .uri("/api/v1/accounts/{accountNumber}/balance", "NONEXISTENT")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void createAccountValidationError() {
        AccountRequest request = AccountRequest.builder()
                .accountNumber("")
                .holder("Test User")
                .build();

        webTestClient.post()
                .uri("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isBadRequest();
    }
}
