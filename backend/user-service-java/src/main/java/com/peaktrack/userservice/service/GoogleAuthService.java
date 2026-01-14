package com.peaktrack.userservice.service;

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

    private final GoogleIdTokenVerifier verifier;

    public GoogleAuthService() {
        this.verifier = new GoogleIdTokenVerifier.Builder(
            new NetHttpTransport(),
            GsonFactory.getDefaultInstance()
        )
        // Pas besoin de setAudience ici, on le vérifie manuellement
        .build();
    }

    public Map<String, Object> verifyGoogleToken(String idToken) {
        try {
            // Vérifie le token avec la bibliothèque Google
            GoogleIdToken token = verifier.verify(idToken);

            if (token == null) {
                logger.error("Invalid Google ID token");
                return null;
            }

            Payload payload = token.getPayload();

            // Vérifie que le token est pour notre application
            if (!googleClientId.equals(payload.getAudience())) {
                logger.error("Token not issued for this application");
                return null;
            }

            // Vérifie que l'email est vérifié
            if (!payload.getEmailVerified()) {
                logger.error("Email not verified by Google");
                return null;
            }

            // Retourne les infos utilisateur
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("sub", payload.getSubject()); // Google ID
            userInfo.put("email", payload.getEmail());
            userInfo.put("email_verified", payload.getEmailVerified().toString());
            userInfo.put("name", (String) payload.get("name"));
            userInfo.put("given_name", (String) payload.get("given_name"));
            userInfo.put("family_name", (String) payload.get("family_name"));
            userInfo.put("picture", (String) payload.get("picture"));

            logger.info("✅ Google token verified successfully for: {}", payload.getEmail());
            return userInfo;

        } catch (Exception e) {
            logger.error("❌ Error verifying Google token: {}", e.getMessage());
            return null;
        }
    }
}