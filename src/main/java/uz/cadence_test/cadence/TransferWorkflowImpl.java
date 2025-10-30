package uz.cadence_test.cadence;

import com.uber.cadence.activity.ActivityOptions;
import com.uber.cadence.common.RetryOptions;
import com.uber.cadence.workflow.Saga;
import com.uber.cadence.workflow.Workflow;
import lombok.extern.slf4j.Slf4j;
import uz.cadence_test.domain.BillStatusEnum;
import uz.cadence_test.dto.TransactionDto;
import uz.cadence_test.dto.TransactionItemDto;

import java.time.Duration;

@Slf4j
public class TransferWorkflowImpl implements TransferWorkflow {

    private final ActivityOptions transferOption = new ActivityOptions.Builder()
            .setScheduleToCloseTimeout(Duration.ofSeconds(20))
            .setRetryOptions(
                    new RetryOptions.Builder()
                            .setInitialInterval(Duration.ofSeconds(2))
                            .setMaximumAttempts(1).build()
            )
            .build();

    private final TransferActivity transferActivity = Workflow.newActivityStub(TransferActivity.class, transferOption);

    @Override
    public BillStatusEnum transfer(TransactionDto dto) {
        Saga.Options sagaOptions = new Saga.Options.Builder().setParallelCompensation(true).build();
        Saga saga = new Saga(sagaOptions);

        try {
            TransactionItemDto withdrawDto = TransactionItemDto
                    .builder()
                    .cardId(dto.getCardId())
                    .amount(dto.getAmount())
                    .billId(dto.getBillId())
                    .createDateTime(dto.getCreateDateTime())
                    .build();

            transferActivity.withdraw(withdrawDto);
            saga.addCompensation(transferActivity::withdrawReverse, withdrawDto);

            transferActivity.successBill(withdrawDto);
            transferActivity.paidBill(dto.getBillId());

            return BillStatusEnum.PAID;
        } catch (Exception e) {
            log.error("Error TransferWorkflow: {}", e.getMessage());
            saga.compensate();

            transferActivity.rollbackBill(dto.getBillId());

            throw new RuntimeException(e);
        }
    }
}
