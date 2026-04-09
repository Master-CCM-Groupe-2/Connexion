package com.devinette.userservice.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken.Payload;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Service
public class GoogleAuthService {

    private static final Logger logger = LoggerFactory.getLogger(GoogleAuthService.class);

    @Value("${google.client.id}")
    private String googleClientId;

    // Ne plus construire le verifier dans le constructeur
    private GoogleIdTokenVerifier buildVerifier() {
        return new GoogleIdTokenVerifier.Builder(
            new NetHttpTransport(),
            GsonFactory.getDefaultInstance()
        )
        .setAudience(Collections.singletonList(googleClientId))  // ← maintenant googleClientId est injecté
        .build();
    }

    public Map<String, Object> verifyGoogleToken(String idToken) {
        try {
            GoogleIdToken token = buildVerifier().verify(idToken);

            if (token == null) {
                logger.error("Invalid Google ID token");
                return null;
            }

            Payload payload = token.getPayload();

            // Plus besoin de vérifier l'audience manuellement, setAudience s'en charge
            if (!payload.getEmailVerified()) {
                logger.error("Email not verified by Google");
                return null;
            }

            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("sub", payload.getSubject());
            userInfo.put("email", payload.getEmail());
            userInfo.put("email_verified", payload.getEmailVerified().toString());
            userInfo.put("name", (String) payload.get("name"));
            userInfo.put("given_name", (String) payload.get("given_name"));
            userInfo.put("family_name", (String) payload.get("family_name"));
            userInfo.put("picture", (String) payload.get("picture"));

            logger.info("✅ Google token verified for: {}", payload.getEmail());
            return userInfo;

        } catch (Exception e) {
            logger.error("❌ Error verifying Google token: {}", e.getMessage());
            return null;
        }
    }
}