package co.com.bancolombia.api.model.transaction;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Solicitud para realizar una transacción (depósito o retiro)")
public class TransactionRequest {
    @NotNull(message = "Monto requerido")
    @Positive(message = "El monto debe ser positivo")
    @Schema(description = "Monto de la transacción (debe ser positivo)", example = "500.00", required = true)
    private BigDecimal amount;


}
