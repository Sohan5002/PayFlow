package com.payflow.ledger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Entry point of the ledger-service. Also scans com.payflow.common for the shared error, logging and health beans. */
@SpringBootApplication(scanBasePackages = {"com.payflow.ledger", "com.payflow.common"})
public class LedgerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LedgerServiceApplication.class, args);
    }
}
