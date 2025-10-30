package uz.cadence_test.dto;

import lombok.*;
import uz.cadence_test.domain.BillStatusEnum;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BillResponse {
    private String id;
    private BillStatusEnum status;

    @Override
    public String toString() {
        return "{" +
            "\"id\": \"" + id + "\"," +
            "\"status\": \"" + status + "\"" +
            "}";
    }
}
