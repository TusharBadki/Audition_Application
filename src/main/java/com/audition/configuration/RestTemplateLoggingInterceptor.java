package com.audition.configuration;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

@Slf4j
public class RestTemplateLoggingInterceptor implements ClientHttpRequestInterceptor {

    @Override
    public ClientHttpResponse intercept(final HttpRequest request, final byte[] body,
        final ClientHttpRequestExecution execution)
        throws IOException {
        logRequestParameters(request, body);
        final ClientHttpResponse response = execution.execute(request, body);
        logResponseStatus(response);
        return response;
    }

    private void logRequestParameters(final HttpRequest request, final byte[] requestBody) {
        log.info("Incoming request {} call for url '{}'", request.getMethod(), request.getURI());

        if (requestBody.length > 0) {
            log.debug("Request Body: {}", new String(requestBody, StandardCharsets.UTF_8));
        }
    }

    private void logResponseStatus(final ClientHttpResponse response) throws IOException {
        log.info("Response status: {}", response.getStatusCode());

        final byte[] responseBody = response.getBody().readAllBytes();
        if (responseBody.length > 0) {
            log.debug("Response Body: {}", new String(responseBody, StandardCharsets.UTF_8));
        }
    }
}