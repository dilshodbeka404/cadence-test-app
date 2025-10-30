package uz.cadence_test.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uz.cadence_test.dto.BillResponse;
import uz.cadence_test.dto.CreateRequest;
import uz.cadence_test.dto.PayRequest;
import uz.cadence_test.service.ProcessingService;

@Slf4j
@RestController
@RequestMapping("/bill-process")
@RequiredArgsConstructor
public class ProcessingController {

    private final ProcessingService processingService;

    @PostMapping
    public ResponseEntity<BillResponse> createBill(@RequestBody CreateRequest request) {
        BillResponse response = processingService.createBill(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping
    public ResponseEntity<BillResponse> payBill(@RequestBody PayRequest request) {
        BillResponse response = processingService.payBill(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
