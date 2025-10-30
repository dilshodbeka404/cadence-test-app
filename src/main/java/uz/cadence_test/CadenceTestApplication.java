package uz.cadence_test;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class CadenceTestApplication {

    public static void main(String[] args) {
        SpringApplication.run(CadenceTestApplication.class, args);
    }

}
