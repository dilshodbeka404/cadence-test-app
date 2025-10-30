package uz.cadence_test.domain;

import com.google.common.collect.Maps;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import uz.cadence_test.dto.OutboundTransactionHoldEmbedded;

import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "card")
@Data
public class Card {

    @Id
    private String id;

    private Long balance;

    private Long outboundBalance;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "outbound_transaction_hold", columnDefinition = "jsonb")
    private Map<String, OutboundTransactionHoldEmbedded> outboundTransactionHold = new HashMap<>();

    public Map<String, OutboundTransactionHoldEmbedded> getOutboundTransactionHold() {
        if (outboundTransactionHold == null) {
            outboundTransactionHold = Maps.newHashMap();
        }
        return outboundTransactionHold;
    }
}

