
package com.payflow.auth.security;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtKeyProvider {

    private final PrivateKey privateKey;
    public JwtKeyProvider(
            @Value("${PAYFLOW_JWT_PRIVATE_KEY_PATH}") String privateKeyPath) {

        try {
            String pem = Files.readString(Path.of(privateKeyPath));

            String base64Key = pem
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s", "");

            byte[] keyBytes = Base64.getDecoder().decode(base64Key);

            PKCS8EncodedKeySpec keySpec =
                    new PKCS8EncodedKeySpec(keyBytes);

            KeyFactory keyFactory = KeyFactory.getInstance("RSA");

            this.privateKey = keyFactory.generatePrivate(keySpec);

        } catch (IOException | GeneralSecurityException exception) {
            throw new IllegalStateException(
                    "Failed to load JWT RSA private key", exception);
        }
    }

    public PrivateKey getPrivateKey() {
        return privateKey;
    }
}
