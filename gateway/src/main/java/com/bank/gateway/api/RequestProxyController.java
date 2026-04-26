package com.bank.gateway.api;

import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class RequestProxyController {
    private final WebClient client = WebClient.create();

    private static final Map<String, String> SERVICE_MAP = Map.of(
            "auth", "http://localhost:8081",
            "account", "http://localhost:8082",
            "transaction", "http://localhost:8083",
            "loan", "http://localhost:8084",
            "risk", "http://localhost:8085",
            "report", "http://localhost:8086",
            "merchant", "http://localhost:8087",
            "dbadmin", "http://localhost:8088"
    );

    @PostMapping("/api/request")
    public Mono<ResponseEntity<String>> request(@RequestParam("service") String service,
                                                @RequestParam("path") String path,
                                                @RequestParam(value = "method", defaultValue = "POST") String method,
                                                @RequestBody(required = false) String body,
                                                @RequestHeader(value = "X-Db-Admin-Token", required = false) String dbAdminToken) {
        String base = SERVICE_MAP.get(service);
        if (!StringUtils.hasText(base)) {
            return Mono.just(ResponseEntity.badRequest().body("unknown service"));
        }
        HttpMethod httpMethod;
        try {
            httpMethod = HttpMethod.valueOf(method.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return Mono.just(ResponseEntity.badRequest().body("unsupported method: " + method));
        }
        String url = base + (path.startsWith("/") ? path : "/" + path);
        WebClient.RequestBodySpec spec = client.method(httpMethod).uri(url);
        if (StringUtils.hasText(dbAdminToken)) {
            spec = spec.header("X-Db-Admin-Token", dbAdminToken);
        }
        if (body != null && !body.isBlank()) {
            return spec.contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .toEntity(String.class)
                    .onErrorResume(WebClientResponseException.class, ex ->
                            Mono.just(ResponseEntity.status(ex.getStatusCode()).body(ex.getResponseBodyAsString())));
        }
        return spec.retrieve()
                .toEntity(String.class)
                .onErrorResume(WebClientResponseException.class, ex ->
                        Mono.just(ResponseEntity.status(ex.getStatusCode()).body(ex.getResponseBodyAsString())));
    }
}
