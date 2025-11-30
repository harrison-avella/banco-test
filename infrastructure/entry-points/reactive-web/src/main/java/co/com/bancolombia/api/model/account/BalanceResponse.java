package co.com.bancolombia.api.model.account;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta con el saldo actual de una cuenta")
public class BalanceResponse {
    @Schema(description = "Saldo actual de la cuenta", example = "1500.00")
    private BigDecimal balance;
}
