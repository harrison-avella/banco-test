package co.com.bancolombia.r2dbc.account;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "account")
public class AccountData {

    @Id
    private UUID id;
    private String accountNumber;
    private String holder;
    private BigDecimal balance;
    private LocalDateTime createdAt;
    private Boolean active;
}
