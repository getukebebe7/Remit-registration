package com.gk.remit_registration.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.io.InputStream;

@Configuration
public class FirebaseConfig {

    private static final Logger log = LoggerFactory.getLogger(FirebaseConfig.class);

    private final Resource serviceAccountResource;

    public FirebaseConfig(@Value("${firebase.service-account-file:classpath:firebase-adminsdk-fbsvc-bccb23697c.json}") Resource serviceAccountResource) {
        this.serviceAccountResource = serviceAccountResource;
    }

    /**
     * Exposes a configured FirebaseApp bean. If an app is already initialized this method will
     * return the existing instance.
     *
     * @return initialized FirebaseApp
     * @throws IOException if the service account can't be read
     */
    @Bean
    public FirebaseApp firebaseApp() throws IOException {
        if (serviceAccountResource == null || !serviceAccountResource.exists() || !serviceAccountResource.isReadable()) {
            String msg = "Firebase service account file not found or not readable: " + serviceAccountResource;
            log.error(msg);
            throw new IllegalStateException(msg);
        }

        try (InputStream stream = serviceAccountResource.getInputStream()) {
            GoogleCredentials credentials = GoogleCredentials.fromStream(stream);
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(credentials)
                    .build();

            if (FirebaseApp.getApps().isEmpty()) {
                log.info("Initializing FirebaseApp with credentials from {}", serviceAccountResource);
                return FirebaseApp.initializeApp(options);
            }

            log.debug("FirebaseApp instance already exists, returning existing instance");
            return FirebaseApp.getInstance();
        }
    }

    @PreDestroy
    public void shutDown() {
        // Clean up FirebaseApp instances on shutdown to avoid resource leaks
        for (FirebaseApp app : FirebaseApp.getApps()) {
            try {
                log.info("Deleting FirebaseApp: {}", app.getName());
                app.delete();
            } catch (Exception ex) {
                log.warn("Failed to delete FirebaseApp {}: {}", app.getName(), ex.getMessage());
            }
        }
    }
}
