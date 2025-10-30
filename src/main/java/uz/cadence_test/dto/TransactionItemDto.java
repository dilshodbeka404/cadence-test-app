package uz.cadence_test.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionItemDto {
    private String cardId;
    private Long amount;
    private String billId;
    private LocalDateTime createDateTime;
}
