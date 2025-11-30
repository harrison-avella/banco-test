package co.com.bancolombia.api.model.error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta de error estándar")
public class ErrorResponse {
    @Schema(description = "Mensaje descriptivo del error", example = "Cuenta no encontrada")
    private String message;
    
    @Schema(description = "Código de estado HTTP", example = "404")
    private int status;
    
    @Schema(description = "Fecha y hora del error", example = "2024-01-15T10:30:00")
    private LocalDateTime timestamp;
}
