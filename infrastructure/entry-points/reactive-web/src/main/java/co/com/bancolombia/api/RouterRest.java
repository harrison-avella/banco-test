package co.com.bancolombia.api;

import co.com.bancolombia.api.account.AccountHandler;
import co.com.bancolombia.api.model.account.AccountRequest;
import co.com.bancolombia.api.model.account.AccountResponse;
import co.com.bancolombia.api.model.account.BalanceResponse;
import co.com.bancolombia.api.model.error.ErrorResponse;
import co.com.bancolombia.api.model.transaction.TransactionRequest;
import co.com.bancolombia.api.model.transaction.TransactionResponse;
import co.com.bancolombia.api.transaction.TransactionHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class RouterRest {

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = "/api/v1/accounts",
                    method = RequestMethod.POST,
                    beanClass = AccountHandler.class,
                    beanMethod = "createAccount",
                    operation = @Operation(
                            operationId = "createAccount",
                            summary = "Crear nueva cuenta bancaria",
                            description = "Crea una nueva cuenta bancaria con saldo inicial de 0",
                            tags = {"Cuentas"},
                            requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = AccountRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Cuenta creada exitosamente",
                                            content = @Content(schema = @Schema(implementation = AccountResponse.class))),
                                    @ApiResponse(responseCode = "400", description = "Datos de validación inválidos",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                                    @ApiResponse(responseCode = "409", description = "Cuenta duplicada",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/accounts",
                    method = RequestMethod.GET,
                    beanClass = AccountHandler.class,
                    beanMethod = "listAccounts",
                    operation = @Operation(
                            operationId = "listAccounts",
                            summary = "Listar todas las cuentas",
                            description = "Obtiene un listado de todas las cuentas bancarias registradas",
                            tags = {"Cuentas"},
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Listado de cuentas",
                                            content = @Content(schema = @Schema(implementation = AccountResponse.class)))
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/accounts/{accountNumber}/balance",
                    method = RequestMethod.GET,
                    beanClass = AccountHandler.class,
                    beanMethod = "getBalanceByAccountNumber",
                    operation = @Operation(
                            operationId = "getBalance",
                            summary = "Consultar saldo",
                            description = "Obtiene el saldo actual de una cuenta por su número",
                            tags = {"Cuentas"},
                            parameters = {@Parameter(name = "accountNumber", in = ParameterIn.PATH, description = "Número de cuenta", required = true)},
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Saldo consultado",
                                            content = @Content(schema = @Schema(implementation = BalanceResponse.class))),
                                    @ApiResponse(responseCode = "404", description = "Cuenta no encontrada",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/accounts/{accountNumber}/deposit",
                    method = RequestMethod.POST,
                    beanClass = TransactionHandler.class,
                    beanMethod = "depositByAccountNumber",
                    operation = @Operation(
                            operationId = "deposit",
                            summary = "Realizar depósito",
                            description = "Realiza un depósito en una cuenta bancaria",
                            tags = {"Transacciones"},
                            parameters = {@Parameter(name = "accountNumber", in = ParameterIn.PATH, description = "Número de cuenta", required = true)},
                            requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = TransactionRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Depósito realizado",
                                            content = @Content(schema = @Schema(implementation = TransactionResponse.class))),
                                    @ApiResponse(responseCode = "400", description = "Datos de validación inválidos",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                                    @ApiResponse(responseCode = "404", description = "Cuenta no encontrada",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/accounts/{accountNumber}/withdraw",
                    method = RequestMethod.POST,
                    beanClass = TransactionHandler.class,
                    beanMethod = "withdrawByAccountNumber",
                    operation = @Operation(
                            operationId = "withdraw",
                            summary = "Realizar retiro",
                            description = "Realiza un retiro de una cuenta bancaria",
                            tags = {"Transacciones"},
                            parameters = {@Parameter(name = "accountNumber", in = ParameterIn.PATH, description = "Número de cuenta", required = true)},
                            requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = TransactionRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Retiro realizado",
                                            content = @Content(schema = @Schema(implementation = TransactionResponse.class))),
                                    @ApiResponse(responseCode = "400", description = "Saldo insuficiente o datos de validación inválidos",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                                    @ApiResponse(responseCode = "404", description = "Cuenta no encontrada",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/accounts/{accountNumber}/transactions",
                    method = RequestMethod.GET,
                    beanClass = TransactionHandler.class,
                    beanMethod = "getTransactionHistoryByAccountNumber",
                    operation = @Operation(
                            operationId = "getTransactionHistory",
                            summary = "Historial de transacciones",
                            description = "Obtiene el historial completo de transacciones de una cuenta",
                            tags = {"Transacciones"},
                            parameters = {@Parameter(name = "accountNumber", in = ParameterIn.PATH, description = "Número de cuenta", required = true)},
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Historial de transacciones",
                                            content = @Content(schema = @Schema(implementation = TransactionResponse.class))),
                                    @ApiResponse(responseCode = "404", description = "Cuenta no encontrada",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
                            }
                    )
            )
    })
    public RouterFunction<ServerResponse> routerFunction(AccountHandler accountHandler,
                                                         TransactionHandler transactionHandler) {
        return RouterFunctions
                .route()
                .path("/api/v1", builder -> builder
                        .POST("/accounts", accountHandler::createAccount)
                        .GET("/accounts", accountHandler::listAccounts)
                        .GET("/accounts/{accountNumber}/balance", accountHandler::getBalanceByAccountNumber)
                        .POST("/accounts/{accountNumber}/deposit", transactionHandler::depositByAccountNumber)
                        .POST("/accounts/{accountNumber}/withdraw", transactionHandler::withdrawByAccountNumber)
                        .GET("/accounts/{accountNumber}/transactions", transactionHandler::getTransactionHistoryByAccountNumber)
                )
                .build();
    }
}
