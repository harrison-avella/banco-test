package co.com.bancolombia.api.model.account;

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
@Schema(description = "Respuesta con los datos completos de una cuenta bancaria")
public class AccountResponse {
    @Schema(description = "Identificador único interno de la cuenta", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;
    
    @Schema(description = "Número de cuenta bancaria", example = "1234567890")
    private String accountNumber;
    
    @Schema(description = "Nombre del titular de la cuenta", example = "Juan Pérez")
    private String holder;
    
    @Schema(description = "Saldo actual de la cuenta", example = "1500.00")
    private BigDecimal balance;
    
    @Schema(description = "Fecha y hora de creación de la cuenta", example = "2024-01-15T10:30:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "Estado de la cuenta (activa/inactiva)", example = "true")
    private Boolean active;
}
