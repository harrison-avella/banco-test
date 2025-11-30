package co.com.bancolombia.api.account;

import co.com.bancolombia.api.error.ErrorHandler;
import co.com.bancolombia.api.model.account.AccountRequest;
import co.com.bancolombia.api.model.account.AccountResponse;
import co.com.bancolombia.api.model.account.BalanceResponse;
import co.com.bancolombia.model.account.Account;
import co.com.bancolombia.usecase.account.AccountUseCase;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountHandler{

    private final AccountUseCase accountUseCase;
    private final Validator validator;

    public Mono<ServerResponse> createAccount(ServerRequest request) {
        return request.bodyToMono(AccountRequest.class)
                .flatMap(this::validate)
                .doOnNext(req -> log.info("Creating account: {}", req.getAccountNumber()))
                .flatMap(req -> {
                    Account account = Account.builder()
                            .accountNumber(req.getAccountNumber())
                            .holder(req.getHolder())
                            .build();
                    return accountUseCase.createAccount(account);
                })
                .doOnSuccess(acc -> log.info("Account created successfully: {}", acc.getId()))
                .flatMap(account -> ServerResponse.status(201).bodyValue(toResponse(account)))
                .onErrorResume(this::handleError);
    }

    public Mono<ServerResponse> listAccounts(ServerRequest request) {
        log.info("Listing all accounts");
        return ServerResponse.ok()
                .body(accountUseCase.listAccounts().map(this::toResponse), AccountResponse.class);
    }

    public Mono<ServerResponse> getBalanceByAccountNumber(ServerRequest request) {
        String accountNumber = request.pathVariable("accountNumber");
        log.info("Getting balance for account number: {}", accountNumber);
        return accountUseCase.getBalanceByAccountNumber(accountNumber)
                .flatMap(balance -> ServerResponse.ok()
                        .bodyValue(BalanceResponse.builder().balance(balance).build()))
                .onErrorResume(this::handleError);
    }

    private <T> Mono<T> validate(T object) {
        var violations = validator.validate(object);
        if (!violations.isEmpty()) {
            String errors = violations.stream()
                    .map(v -> v.getMessage())
                    .collect(Collectors.joining(", "));
            return Mono.error(new IllegalArgumentException(errors));
        }
        return Mono.just(object);
    }

    private AccountResponse toResponse(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .holder(account.getHolder())
                .balance(account.getBalance())
                .createdAt(account.getCreatedAt())
                .active(account.getActive())
                .build();
    }

    private Mono<ServerResponse> handleError(Throwable error) {
        return ErrorHandler.handleError(error);
    }

}
