package com.payflow.wallet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Entry point of the wallet-service. Also scans com.payflow.common for the shared error, logging and health beans. */
@SpringBootApplication(scanBasePackages = {"com.payflow.wallet", "com.payflow.common"})
public class WalletServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(WalletServiceApplication.class, args);
    }
}
