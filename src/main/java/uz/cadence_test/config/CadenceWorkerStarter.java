package uz.cadence_test.config;

import com.uber.cadence.DescribeDomainResponse;
import com.uber.cadence.ListDomainsRequest;
import com.uber.cadence.ListDomainsResponse;
import com.uber.cadence.RegisterDomainRequest;
import com.uber.cadence.serviceclient.IWorkflowService;
import com.uber.cadence.worker.Worker;
import com.uber.cadence.worker.WorkerFactory;
import com.uber.cadence.worker.WorkerOptions;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.apache.thrift.TException;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import uz.cadence_test.cadence.TransferActivity;
import uz.cadence_test.cadence.TransferWorkflowImpl;

import java.util.List;

import static uz.cadence_test.config.CadenceConfiguration.TASK_LIST;


@Component
@Slf4j
public class CadenceWorkerStarter {

    private final WorkerFactory workerFactory;
    private final WorkerOptions workerOptions;
    private final IWorkflowService workflowService;
    private final TransferActivity transferActivity;

    public CadenceWorkerStarter(
        WorkerFactory workerFactory,
        WorkerOptions workerOptions,
        IWorkflowService workflowService,
        TransferActivity transferActivity
    ) {
        this.workerFactory = workerFactory;
        this.workerOptions = workerOptions;
        this.workflowService = workflowService;
        this.transferActivity = transferActivity;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void startWorkerFactory() throws TException {
        if (!domainExists()) {
            registerDomain();
        }
        createWorkers();
        workerFactory.start();
    }

    @PreDestroy
    public void shutdownWorkerFactory() {
        workerFactory.shutdown();
    }

    private void registerDomain() throws TException {
        RegisterDomainRequest request = new RegisterDomainRequest();
        request.setDescription("local-test");
        request.setEmitMetric(false);
        request.setName("local-test");
        request.setWorkflowExecutionRetentionPeriodInDays(30);

        workflowService.RegisterDomain(request);
    }

    private void createWorkers() {
        Worker worker = workerFactory.newWorker(TASK_LIST, workerOptions);
        worker.registerWorkflowImplementationTypes(TransferWorkflowImpl.class);
        worker.registerActivitiesImplementations(transferActivity);
    }

    private boolean domainExists() throws TException {
        try {
            ListDomainsRequest listDomainsRequest = new ListDomainsRequest();
            ListDomainsResponse response = workflowService.ListDomains(listDomainsRequest);
            List<DescribeDomainResponse> domains = response.getDomains();

            return domains.stream().anyMatch(d -> d.domainInfo.name.equals("local-test"));
        } catch (UnsupportedOperationException e) {
            return true;
        }
    }
}
