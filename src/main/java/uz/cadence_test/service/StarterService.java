package uz.cadence_test.service;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import uz.cadence_test.dto.BillResponse;
import uz.cadence_test.dto.CreateRequest;
import uz.cadence_test.dto.PayRequest;

@Service
@RequiredArgsConstructor
@Slf4j
public class StarterService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    private static final String BASE_URL = "http://localhost:8191/bill-process";

    public void createAndPayBill(String cardId, Long amount) throws JsonProcessingException {
        BillResponse createResponse = createBill(cardId, amount);
        if (createResponse == null) return;
        payBill(createResponse);
    }

    private BillResponse createBill(String cardId, Long amount) throws JsonProcessingException {
        CreateRequest createRequest = new CreateRequest(cardId, amount);
        ResponseEntity<String> createResponseEntity = restTemplate.exchange(BASE_URL, HttpMethod.POST, new HttpEntity<>(createRequest), String.class);
        log.info("ResponseEntity: {}", createResponseEntity.getBody());
        if (createResponseEntity.getStatusCode() != HttpStatus.CREATED) {
            log.error("createResponseEntity.getStatusCode(): {}", createResponseEntity.getStatusCode());
            return null;
        }
        BillResponse createResponse = objectMapper.readValue(createResponseEntity.getBody(), BillResponse.class);
        if (createResponse == null) {
            log.error("createResponseEntity.getBody(): {}", createResponseEntity.getBody());
            return null;
        }
        log.info("Created Bill with id: {}, status: {}", createResponse.getId(), createResponse.getStatus());
        return createResponse;
    }

    private void payBill(BillResponse createResponse) throws JsonProcessingException {
        PayRequest payRequest = new PayRequest(createResponse.getId());
        ResponseEntity<String> payResponseEntity = restTemplate.exchange(BASE_URL, HttpMethod.PUT, new HttpEntity<>(payRequest), String.class);
        if (payResponseEntity.getStatusCode() != HttpStatus.OK) {
            log.error("payResponseEntity.getStatusCode(): {}", payResponseEntity.getStatusCode());
            return;
        }
        BillResponse payResponse = objectMapper.readValue(payResponseEntity.getBody(), BillResponse.class);
        if (payResponse == null) {
            log.error("payResponseEntity.getBody(): {}", payResponseEntity.getBody());
            return;
        }
        log.info("Pay Bill with id: {}, status: {}", payResponse.getId(), payResponse.getStatus());
    }
}
