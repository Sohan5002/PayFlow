
package com.payflow.auth.client;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import com.payflow.auth.service.TokenService;

@Component
public class WalletClient {

    private final RestClient walletRestClient;
    private final TokenService tokenService;
    private final String clientId;

    public WalletClient(
            RestClient walletRestClient,
            TokenService tokenService,
            @Value("${PAYFLOW_AUTH_SERVICE_CLIENT_ID:auth-service}") String clientId) {

        this.walletRestClient = walletRestClient;
        this.tokenService = tokenService;
        this.clientId = clientId;
    }

    private String getServiceToken() {
        return tokenService.generateServiceToken(clientId);
    }

    public boolean createWallet(UUID userId) {
        try {
            return Boolean.TRUE.equals(
                    walletRestClient.post()
                            .uri("/internal/v1/wallets")
                            .header(HttpHeaders.AUTHORIZATION,
                                    "Bearer " + getServiceToken())
                            .body(Map.of("userId", userId.toString()))
                            .exchange((request, response) -> {
                                int status = response.getStatusCode().value();
                                return status == 200 || status == 201;
                            })
            );

        } catch (RestClientException exception) {
            return false;
        }
    }

    public Optional<Boolean> hasWallet(UUID userId) {
        try {
            return walletRestClient.get()
                    .uri("/internal/v1/wallets/by-user/{userId}", userId)
                    .header(HttpHeaders.AUTHORIZATION,
                            "Bearer " + getServiceToken())
                    .exchange((request, response) -> {
                        int status = response.getStatusCode().value();

                        if (status == 200) {
                            return Optional.of(true);
                        }

                        if (status == 404) {
                            return Optional.of(false);
                        }

                        return Optional.empty();
                    });

        } catch (RestClientException exception) {
            return Optional.empty();
        }
    }
    public Optional<WalletUserIdsResponse> getWalletUserIds(
            UUID after,
            int limit
    ) {
        try {
            WalletUserIdsResponse response = walletRestClient.get()
                    .uri(uriBuilder -> {
                        var builder = uriBuilder
                                .path("/internal/v1/wallets/user-ids")
                                .queryParam("limit", limit);

                        if (after != null) {
                            builder.queryParam("after", after);
                        }

                        return builder.build();
                    })
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            "Bearer " + getServiceToken()
                    )
                    .retrieve()
                    .body(WalletUserIdsResponse.class);

            return Optional.ofNullable(response);

        } catch (RestClientException exception) {
            return Optional.empty();
        }


    }
}
