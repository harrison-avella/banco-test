package co.com.bancolombia.api.model.transaction;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta con los detalles de una transacción realizada")
public class TransactionResponse {
    @Schema(description = "Identificador único de la transacción", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;
    
    @Schema(description = "Identificador de la cuenta asociada", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID accountId;
    
    @Schema(description = "Tipo de transacción", example = "DEPOSIT", allowableValues = {"DEPOSIT", "WITHDRAWAL"})
    private String type;
    
    @Schema(description = "Monto de la transacción", example = "500.00")
    private BigDecimal amount;
    
    @Schema(description = "Saldo anterior a la transacción", example = "1000.00")
    private BigDecimal previousBalance;
    
    @Schema(description = "Saldo después de la transacción", example = "1500.00")
    private BigDecimal newBalance;
    
    @Schema(description = "Fecha y hora de la transacción", example = "2024-01-15T10:30:00")
    private LocalDateTime occurredAt;
}
