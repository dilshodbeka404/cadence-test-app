package uz.cadence_test.service;


import com.uber.cadence.WorkflowIdReusePolicy;
import com.uber.cadence.client.WorkflowClient;
import com.uber.cadence.client.WorkflowOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import uz.cadence_test.cadence.TransferWorkflow;
import uz.cadence_test.config.GenerateUUID7;
import uz.cadence_test.domain.Bill;
import uz.cadence_test.domain.BillStatusEnum;
import uz.cadence_test.domain.Card;
import uz.cadence_test.dto.*;
import uz.cadence_test.repository.BillRepository;
import uz.cadence_test.repository.CardRepository;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static uz.cadence_test.config.CadenceConfiguration.TASK_LIST;

@Slf4j
@Service
@Transactional
public class ProcessingService {

    private final CardRepository cardRepository;
    private final BillRepository billRepository;
    private final WorkflowClient workflowClient;

    public ProcessingService(
            CardRepository cardRepository,
            BillRepository billRepository,
            WorkflowClient workflowClient
    ) {
        this.cardRepository = cardRepository;
        this.billRepository = billRepository;
        this.workflowClient = workflowClient;
    }

    public BillResponse createBill(CreateRequest request) {
        Card card = cardRepository.findById(request.getCardId())
                .orElseThrow(() -> new IllegalArgumentException("Card not found id: " + request.getCardId()));

        if (card.getBalance() < request.getAmount()) {
            throw new IllegalArgumentException("Not enough balance");
        }

        Bill bill = new Bill();
        bill.setId(GenerateUUID7.getId());
        bill.setAmount(request.getAmount());
        bill.setCardId(card.getId());
        bill.setStatus(BillStatusEnum.CREATED);
        billRepository.save(bill);

        return new BillResponse(bill.getId(), BillStatusEnum.CREATED);
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public BillResponse payBill(PayRequest request) {
        Bill bill = billRepository.findBillByIdAndLock(request.getId())
                .orElseThrow(() -> new IllegalArgumentException("Bill not found id: " + request.getId()));

        BillResponse response = new BillResponse();
        if (BillStatusEnum.PAID.equals(bill.getStatus()) || BillStatusEnum.CANCELED.equals(bill.getStatus())) {
            response.setId(bill.getId());
            response.setStatus(bill.getStatus());
            return response;
        }

        Card card = cardRepository.findById(bill.getCardId())
                .orElseThrow(() -> new IllegalArgumentException("Card not found id: " + bill.getCardId()));

        if (card.getBalance() < bill.getAmount()) {
            throw new IllegalArgumentException("Not enough balance");
        }

        bill.setStatus(BillStatusEnum.PENDING);
        this.saveBill(bill);

        BillStatusEnum billStatus;
        try {
            WorkflowOptions workflowOptions = new WorkflowOptions.Builder()
                    .setTaskList(TASK_LIST)
                    .setExecutionStartToCloseTimeout(Duration.ofDays(2))
                    .setWorkflowId(bill.getId())
                    .setWorkflowIdReusePolicy(WorkflowIdReusePolicy.RejectDuplicate)
                    .build();

            TransferWorkflow workflow = workflowClient.newWorkflowStub(TransferWorkflow.class, workflowOptions);

            CompletableFuture<BillStatusEnum> future = CompletableFuture.supplyAsync(
                    () ->
                            workflow.transfer(
                                    TransactionDto.builder()
                                            .billId(bill.getId())
                                            .cardId(bill.getCardId())
                                            .amount(bill.getAmount())
                                            .createDateTime(bill.getCreatedDate())
                                            .build()
                            )
            );
            billStatus = future.get(5, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            log.info("TransferWorkflow future error: 5 seconds -----------------------------");
            log.error(e.getMessage());

            response.setId(bill.getId());
            response.setStatus(BillStatusEnum.PENDING);
            return response;
        } catch (Exception e) {
            log.error(e.getMessage());

            response.setId(bill.getId());
            response.setStatus(BillStatusEnum.CANCELED);
            return response;
        }

        response.setId(bill.getId());
        response.setStatus(billStatus);
        return response;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveBill(Bill bill) {
        billRepository.save(bill);
    }

    public void successBill(TransactionItemDto withdrawDto) {
        Card card = cardRepository.findAndLockById(withdrawDto.getCardId())
                .orElseThrow(() -> new IllegalArgumentException("Card not found id: " + withdrawDto.getCardId()));

        card.getOutboundTransactionHold().remove(String.join("_", withdrawDto.getBillId(), withdrawDto.getCardId()));
        card.setOutboundBalance(card.getOutboundBalance() - withdrawDto.getAmount());
        card.setBalance(card.getBalance() - withdrawDto.getAmount());
        cardRepository.save(card);
    }

    @Transactional(propagation = Propagation.REQUIRED, timeout = 20, rollbackFor = Exception.class)
    public void paidBill(String billId) {
        Bill bill = billRepository.findById(billId).orElse(null);
        if (bill == null) {
            log.info(" =========== In successBill() method: Bill not found, id: {} ============= ", billId);
            return;
        }
        bill.setStatus(BillStatusEnum.PAID);
        billRepository.save(bill);
    }

    public void rollbackBill(String billId) {
        Bill bill = billRepository.findById(billId).orElse(null);
        if (bill == null) {
            log.info(" =========== In rollbackBill() method: Bill not found, id: {} ============= ", billId);
            return;
        }
        bill.setStatus(BillStatusEnum.CANCELED);
        billRepository.save(bill);
    }
}
