package com.digitalfix.bff.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@RestController
@CrossOrigin(origins = {"http://localhost:5173", "https://digitalfix-app.duckdns.org"})
@RequestMapping("/api/catalog")
public class CatalogProxyController {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${CATALOG_SERVICE_URL:http://ms-catalog:8081/api/catalog/services}")
    private String catalogUrl;

    private HttpHeaders buildHeaders(String authHeader) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (authHeader != null && !authHeader.isBlank()) {
            headers.set("Authorization", authHeader);
        }
        return headers;
    }

    @GetMapping("/services")
    public ResponseEntity<?> getCatalogServices(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            HttpEntity<Void> entity = new HttpEntity<>(buildHeaders(authHeader));
            return ResponseEntity.ok(restTemplate.exchange(catalogUrl, HttpMethod.GET, entity, Object.class).getBody());
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        }
    }

    @PostMapping("/services")
    public ResponseEntity<?> createCatalogService(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody Object item) {
        try {
            HttpEntity<Object> entity = new HttpEntity<>(item, buildHeaders(authHeader));
            return ResponseEntity.ok(restTemplate.exchange(catalogUrl, HttpMethod.POST, entity, Object.class).getBody());
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        }
    }

    @PutMapping("/services/{id}")
    public ResponseEntity<?> updateCatalogService(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody Object item) {
        try {
            HttpEntity<Object> entity = new HttpEntity<>(item, buildHeaders(authHeader));
            restTemplate.exchange(catalogUrl + "/" + id, HttpMethod.PUT, entity, Object.class);
            return ResponseEntity.ok("Repuesto actualizado vía BFF");
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        }
    }

    @DeleteMapping("/services/{id}")
    public ResponseEntity<?> deleteCatalogService(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            HttpEntity<Void> entity = new HttpEntity<>(buildHeaders(authHeader));
            restTemplate.exchange(catalogUrl + "/" + id, HttpMethod.DELETE, entity, Object.class);
            return ResponseEntity.ok("Repuesto eliminado vía BFF");
        } catch (HttpStatusCodeException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getResponseBodyAsString());
        }
    }
}