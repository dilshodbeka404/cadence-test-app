package uz.cadence_test.cadence;

import com.uber.cadence.workflow.Workflow;
import org.springframework.stereotype.Component;
import uz.cadence_test.dto.TransactionItemDto;
import uz.cadence_test.service.CardService;
import uz.cadence_test.service.ProcessingService;

@Component
public class TransferActivityImpl implements TransferActivity {

    private final CardService cardService;
    private final ProcessingService processingService;

    public TransferActivityImpl(CardService cardService, ProcessingService processingService) {
        this.cardService = cardService;
        this.processingService = processingService;
    }

    @Override
    public void withdraw(TransactionItemDto itemDto) {
        try {
            cardService.withdraw(itemDto);
        } catch (Exception e) {
            throw Workflow.wrap(new RuntimeException(e.getMessage()));
        }
    }

    @Override
    public void withdrawReverse(TransactionItemDto itemDto) {
        cardService.withdrawReverse(itemDto);
    }

    @Override
    public void successBill(TransactionItemDto withdrawDto) {
        processingService.successBill(withdrawDto);
    }

    @Override
    public void paidBill(String billId) {
        processingService.paidBill(billId);
    }

    @Override
    public void rollbackBill(String billId) {
        processingService.rollbackBill(billId);
    }
}
