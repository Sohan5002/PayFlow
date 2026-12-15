
package com.payflow.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.payflow.auth.config.AuthProperties;

/**
 * Entry point of the auth-service.
 * Also scans com.payflow.common for shared beans.
 */
@SpringBootApplication(scanBasePackages = {
        "com.payflow.auth",
        "com.payflow.common"
})
@EnableConfigurationProperties(AuthProperties.class)
@EnableScheduling
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
