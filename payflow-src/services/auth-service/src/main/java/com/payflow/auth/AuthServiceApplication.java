package com.payflow.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Entry point of the auth-service. Also scans com.payflow.common for the shared error, logging and health beans. */
@SpringBootApplication(scanBasePackages = {"com.payflow.auth", "com.payflow.common"})
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
