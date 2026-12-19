package com.mkyong;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.client.EntityExchangeResult;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * Petit adaptateur au-dessus de {@link RestTestClient} qui garde l'API de TestRestTemplate
 * (déprécié depuis Spring Boot 4.2) utilisée par ces tests.
 */
public final class TestHttp {

    private final RestTestClient client;
    private final String username;
    private final String password;

    public TestHttp(RestTestClient client) {
        this(client, null, null);
    }

    private TestHttp(RestTestClient client, String username, String password) {
        this.client = client;
        this.username = username;
        this.password = password;
    }

    public TestHttp withBasicAuth(String username, String password) {
        return new TestHttp(client, username, password);
    }

    public <T> ResponseEntity<T> getForEntity(String uri, Class<T> responseType) {
        return exchange(uri, HttpMethod.GET, null, responseType);
    }

    public <T> ResponseEntity<T> postForEntity(String uri, Object request, Class<T> responseType) {
        HttpEntity<?> entity = request instanceof HttpEntity<?> e ? e : new HttpEntity<>(request);
        return exchange(uri, HttpMethod.POST, entity, responseType);
    }

    public <T> ResponseEntity<T> exchange(String uri, HttpMethod method, HttpEntity<?> entity, Class<T> responseType) {
        RestTestClient.RequestBodySpec spec = client.method(method).uri(uri);
        if (username != null) {
            spec = spec.headers(h -> h.setBasicAuth(username, password));
        }
        if (entity != null) {
            spec = spec.headers(h -> h.addAll(entity.getHeaders()));
        }
        RestTestClient.RequestHeadersSpec<?> ready =
                entity != null && entity.getBody() != null ? spec.body(entity.getBody()) : spec;
        EntityExchangeResult<T> result = ready.exchange().expectBody(responseType).returnResult();
        return ResponseEntity.status(result.getStatus())
                .headers(result.getResponseHeaders())
                .body(result.getResponseBody());
    }
}
