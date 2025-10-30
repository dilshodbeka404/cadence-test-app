package uz.cadence_test.cadence;

import com.uber.cadence.workflow.WorkflowMethod;
import uz.cadence_test.domain.BillStatusEnum;
import uz.cadence_test.dto.TransactionDto;

public interface TransferWorkflow {

    @WorkflowMethod
    BillStatusEnum transfer(TransactionDto dto);
}
