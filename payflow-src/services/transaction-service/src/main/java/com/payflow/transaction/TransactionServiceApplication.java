package com.payflow.transaction;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Entry point of the transaction-service. Also scans com.payflow.common for the shared error, logging and health beans. */
@SpringBootApplication(scanBasePackages = {"com.payflow.transaction", "com.payflow.common"})
public class TransactionServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TransactionServiceApplication.class, args);
    }
}
