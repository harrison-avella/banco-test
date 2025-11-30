package co.com.bancolombia.api.model.account;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Solicitud para crear una nueva cuenta bancaria")
public class AccountRequest {

    @NotBlank(message = "Numero de cuenta requerido")
    @Schema(description = "Número único de la cuenta bancaria", example = "1234567890")
    private String accountNumber;

    @NotBlank(message = "Nombre de propietario requerido")
    @Schema(description = "Nombre completo del titular de la cuenta", example = "Juan Pérez")
    private String holder;
}
