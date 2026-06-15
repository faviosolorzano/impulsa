package com.tecsup.impulsa.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.Map;
import java.util.HashMap;

@Service
public class CloudinaryService {

    @Value("${cloudinary.cloud-name}")
    private String cloudName;

    @Value("${cloudinary.api-key}")
    private String apiKey;

    @Value("${cloudinary.api-secret}")
    private String apiSecret;

    // Sube una imagen en base64 a Cloudinary y devuelve la URL permanente
    public String subirImagen(String base64Image, String carpeta) {
        try {
            RestTemplate restTemplate = new RestTemplate();

            String url = "https://api.cloudinary.com/v1_1/" + cloudName + "/image/upload";

            String dataUri = "data:image/png;base64," + base64Image;

            String credentials = apiKey + ":" + apiSecret;
            String encodedCredentials = Base64.getEncoder()
                    .encodeToString(credentials.getBytes());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Basic " + encodedCredentials);

            Map<String, Object> body = new HashMap<>();
            body.put("file", dataUri);
            body.put("folder", "impulsa-ai/" + carpeta);
            body.put("resource_type", "image");

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return (String) response.getBody().get("secure_url");
            }

            return null;

        } catch (Exception e) {
            throw new RuntimeException("Error al subir imagen a Cloudinary: " + e.getMessage());
        }
    }
}