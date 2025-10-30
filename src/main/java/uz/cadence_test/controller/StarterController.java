package uz.cadence_test.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.cadence_test.service.StarterService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Slf4j
@RestController
@RequestMapping("/starter")
@RequiredArgsConstructor
public class StarterController {

    private final StarterService starterService;

    @GetMapping("/{cardId}")
    public ResponseEntity<Void> testUpdate(@PathVariable String cardId) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(200); // 200 yoki HikariCP pool-size ga mos son
        List<Callable<Void>> tasks = new ArrayList<>();

        long amount = 1000L;
        for (int i = 1; i <= 4000; i++) {
            tasks.add(() -> {
                try {
                    starterService.createAndPayBill(cardId, amount);
                } catch (Exception e) {
                    log.error("Error withdrawing: cardId={}, ex={}", cardId, e.getMessage());
                }
                return null;
            });
        }

        executor.invokeAll(tasks);

        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.MINUTES);

        return ResponseEntity.ok().build();
    }
}
