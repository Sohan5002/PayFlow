
package com.payflow.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.payflow.auth.dto.ServiceTokenRequest;
import com.payflow.auth.dto.ServiceTokenResponse;
import com.payflow.auth.service.ServiceTokenService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/internal/v1/auth")
public class ServiceTokenController {

    private final ServiceTokenService serviceTokenService;

    public ServiceTokenController(
            ServiceTokenService serviceTokenService) {
        this.serviceTokenService = serviceTokenService;
    }

    @PostMapping("/service-token")
    public ResponseEntity<ServiceTokenResponse> generateServiceToken(
            @Valid @RequestBody ServiceTokenRequest request) {

        ServiceTokenResponse response =
                serviceTokenService.generateToken(request);

        return ResponseEntity.ok(response);
    }
}
