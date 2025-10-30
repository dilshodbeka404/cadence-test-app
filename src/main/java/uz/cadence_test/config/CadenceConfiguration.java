package uz.cadence_test.config;

import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.uber.cadence.client.WorkflowClient;
import com.uber.cadence.client.WorkflowClientOptions;
import com.uber.cadence.converter.DataConverter;
import com.uber.cadence.converter.JsonDataConverter;
import com.uber.cadence.serviceclient.ClientOptions;
import com.uber.cadence.serviceclient.IWorkflowService;
import com.uber.cadence.serviceclient.WorkflowServiceTChannel;
import com.uber.cadence.worker.WorkerFactory;
import com.uber.cadence.worker.WorkerFactoryOptions;
import com.uber.cadence.worker.WorkerOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;


@Configuration
public class CadenceConfiguration {

    public static final String TASK_LIST = "CADENCE-TASKS";

    @Value("${cadence.server.host}")
    private String serverHost;

    @Value("${cadence.server.port}")
    private Integer serverPort;

    @Bean
    public WorkflowClientOptions workflowClientOptions() {
        DataConverter dataConverter = new JsonDataConverter(gsonBuilder ->
            gsonBuilder
                .registerTypeAdapter(
                    LocalDateTime.class, (JsonSerializer<LocalDateTime>)
                        (src, typeOfSrc, context) -> new JsonPrimitive(src.toString())
                )
                .registerTypeAdapter(LocalDateTime.class, (JsonDeserializer<LocalDateTime>)
                    (json, typeOfT, context) -> LocalDateTime.parse(json.getAsString())
                )
                .create()
                .newBuilder()
        );

        return WorkflowClientOptions.newBuilder()
            .setDataConverter(dataConverter)
            .setDomain("local-test")
            .build();
    }


    @Bean
    @ConditionalOnMissingBean(WorkflowClient.class)
    public WorkflowClient workflowClient(IWorkflowService workflowService, WorkflowClientOptions workflowClientOptions) {
        return WorkflowClient.newInstance(workflowService, workflowClientOptions);
    }

    @Bean
    @ConditionalOnMissingBean(ClientOptions.class)
    public ClientOptions cadenceClientOptions() {
        return ClientOptions.newBuilder()
            .setClientAppName("apay")
            .setHost(serverHost)
            .setPort(serverPort)
            .build();
    }

    @Bean
    @ConditionalOnMissingBean(IWorkflowService.class)
    public IWorkflowService cadenceClient(ClientOptions clientOptions) {
        return new WorkflowServiceTChannel(clientOptions);
    }

    @Bean
    public WorkerFactoryOptions workerFactoryOptions() {
        return WorkerFactoryOptions
            .newBuilder()
            .setMaxWorkflowThreadCount(1000)
            .setStickyCacheSize(1000)
            .setDisableStickyExecution(false)
            .build();
    }

    @Bean
    @ConditionalOnMissingBean(WorkerFactory.class)
    public WorkerFactory workerFactory(WorkflowClient workflowClient, WorkerFactoryOptions workerFactoryOptions) {
        return new WorkerFactory(workflowClient, workerFactoryOptions);
    }

    @Bean
    public WorkerOptions workerOptions() {
        return WorkerOptions.newBuilder()
            .setMaxConcurrentActivityExecutionSize(200)
            .setMaxConcurrentWorkflowExecutionSize(200)
            .build();
    }
}
