package uz.cadence_test.cadence;

import com.uber.cadence.activity.ActivityMethod;
import org.springframework.stereotype.Component;
import uz.cadence_test.dto.TransactionItemDto;

@Component
public interface TransferActivity {

    @ActivityMethod
    void withdraw(TransactionItemDto itemDto);

    @ActivityMethod
    void withdrawReverse(TransactionItemDto itemDto);

    @ActivityMethod
    void successBill(TransactionItemDto withdrawDto);

    @ActivityMethod
    void paidBill(String billId);

    @ActivityMethod
    void rollbackBill(String billId);
}
