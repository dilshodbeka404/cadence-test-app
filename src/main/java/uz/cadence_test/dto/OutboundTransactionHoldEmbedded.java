package uz.cadence_test.dto;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
public class OutboundTransactionHoldEmbedded implements Serializable {
    private String cardId;
    private Long amount;
    private String billId;
    private LocalDateTime createDateTime;
}
