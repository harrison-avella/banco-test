package co.com.bancolombia.api.transaction;

import co.com.bancolombia.api.error.ErrorHandler;
import co.com.bancolombia.api.model.transaction.TransactionRequest;
import co.com.bancolombia.api.model.transaction.TransactionResponse;
import co.com.bancolombia.model.transaction.Transaction;
import co.com.bancolombia.usecase.transaction.TransactionUseCase;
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
public class TransactionHandler {
    private final TransactionUseCase transactionUseCase;
    private final Validator validator;

    public Mono<ServerResponse> depositByAccountNumber(ServerRequest request) {
        String accountNumber = request.pathVariable("accountNumber");
        return request.bodyToMono(TransactionRequest.class)
                .flatMap(this::validate)
                .doOnNext(req -> log.info("Deposit request for account {}: amount={}", accountNumber, req.getAmount()))
                .flatMap(req -> transactionUseCase.depositByAccountNumber(accountNumber, req.getAmount()))
                .doOnSuccess(tx -> log.info("Deposit completed: {}", tx.getId()))
                .flatMap(tx -> ServerResponse.status(201).bodyValue(toResponse(tx)))
                .onErrorResume(ErrorHandler::handleError);
    }

    public Mono<ServerResponse> withdrawByAccountNumber(ServerRequest request) {
        String accountNumber = request.pathVariable("accountNumber");
        return request.bodyToMono(TransactionRequest.class)
                .flatMap(this::validate)
                .doOnNext(req -> log.info("Withdraw request for account {}: amount={}", accountNumber, req.getAmount()))
                .flatMap(req -> transactionUseCase.withdrawByAccountNumber(accountNumber, req.getAmount()))
                .doOnSuccess(tx -> log.info("Withdraw completed: {}", tx.getId()))
                .flatMap(tx -> ServerResponse.status(201).bodyValue(toResponse(tx)))
                .onErrorResume(ErrorHandler::handleError);
    }

    public Mono<ServerResponse> getTransactionHistoryByAccountNumber(ServerRequest request) {
        String accountNumber = request.pathVariable("accountNumber");
        log.info("Getting transaction history for account number: {}", accountNumber);
        return transactionUseCase.getTransactionHistoryByAccountNumber(accountNumber)
                .collectList()
                .flatMap(transactions -> ServerResponse.ok().bodyValue(transactions.stream()
                        .map(this::toResponse)
                        .toList()))
                .onErrorResume(ErrorHandler::handleError);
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

    private TransactionResponse toResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .accountId(transaction.getAccountId())
                .type(transaction.getType().name())
                .amount(transaction.getAmount())
                .previousBalance(transaction.getPreviousBalance())
                .newBalance(transaction.getNewBalance())
                .occurredAt(transaction.getOccurredAt())
                .build();
    }
}
