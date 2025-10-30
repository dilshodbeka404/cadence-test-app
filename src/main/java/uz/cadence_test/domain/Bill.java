package uz.cadence_test.domain;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;


@Entity
@Table(name = "bill")
@Data
public class Bill {

    @Id
    String id;

    @CreatedDate
    @Column(name = "created_date", updatable = false)
    @JsonIgnore
    LocalDateTime createdDate = LocalDateTime.now();

    @LastModifiedDate
    @Column(name = "updated_date")
    @JsonIgnore
    LocalDateTime updatedDate = LocalDateTime.now();

    @Column(name = "card_id")
    String cardId;

    Long amount;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    BillStatusEnum status;
}
