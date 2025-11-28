package com.phonepe.payment.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.phonepe.payment.common.entity.PaymentServiceConfig;
import com.phonepe.payment.common.service.CommonService;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * HTTP client utility for making secure API calls to PhonePe payment gateway.
 *
 * <p>
 * This client provides a high-level interface for communicating with PhonePe
 * APIs,
 * handling authentication, request/response formatting, and logging. It
 * abstracts
 * the complexity of X-VERIFY signature generation, Base64 encoding, and proper
 * header management required by PhonePe's API specification.
 * </p>
 *
 * <p>
 * Key Features:
 * <ul>
 * <li>Automatic X-VERIFY signature generation for authentication</li>
 * <li>Base64 encoding/decoding of request payloads</li>
 * <li>Structured logging for API calls and responses</li>
 * <li>Support for both POST and GET requests</li>
 * <li>Custom header management</li>
 * <li>Integration with PhonePeWebClientFactory for timeout handling</li>
 * </ul>
 *
 * @author Naveen Manyam
 * @version 1.0
 * @since 1.0
 * @see PhonePeWebClientFactory
 * @see GenerateXVerifyKey
 */
@Component
@Slf4j
public class PhonePeApiClient {

    @Autowired
    private PhonePeWebClientFactory webClientFactory;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CommonService commonService;

    public static class ApiRequest {
        private final String serviceName;
        private final String endpoint;
        private final Object requestPayload;
        private final Map<String, String> headers;

        public ApiRequest(String serviceName, String endpoint, Object requestPayload) {
            this.serviceName = serviceName;
            this.endpoint = endpoint;
            this.requestPayload = requestPayload;
            this.headers = new HashMap<>();
        }

        public ApiRequest addHeader(String key, String value) {
            this.headers.put(key, value);
            return this;
        }

        public String getServiceName() {
            return serviceName;
        }

        public String getEndpoint() {
            return endpoint;
        }

        public Object getRequestPayload() {
            return requestPayload;
        }

        public Map<String, String> getHeaders() {
            return headers;
        }
    }

    @SuppressWarnings("null")
    public String makePostRequest(ApiRequest apiRequest, String transactionId) throws JsonProcessingException {
        PaymentServiceConfig serviceConfig = commonService.getServiceConfig(apiRequest.getServiceName());

        // Convert payload to JSON and encode
        String jsonString = objectMapper.writeValueAsString(apiRequest.getRequestPayload());
        byte[] encodedBytes = Base64.getEncoder().encode(jsonString.getBytes());
        String base64EncodedString = new String(encodedBytes);

        // Generate X-VERIFY
        String path = base64EncodedString + apiRequest.getEndpoint();
        String xVerify = GenerateXVerifyKey.generateXVerify(path, serviceConfig.getSaltKey(),
                serviceConfig.getSaltIndex());

        // Create request wrapper
        Map<String, String> wrapper = new HashMap<>();
        wrapper.put("request", base64EncodedString);

        // Log API call
        StructuredLogger.Patterns.logPhonepeApiCall(log, "PHONEPE_API_CALL",
                serviceConfig.getBaseUrl() + apiRequest.getEndpoint(), wrapper, transactionId);

        // Create WebClient and make request
        WebClient webClient = webClientFactory.createWebClient(serviceConfig);
        long callStart = System.currentTimeMillis();

        String response = webClient.post()
                        .uri(serviceConfig.getBaseUrl() + apiRequest.getEndpoint())
                        .header("X-VERIFY", xVerify)
                        .header("Content-Type", "application/json")
                        .contentType(MediaType.APPLICATION_JSON)
                        .headers(httpHeaders -> apiRequest.getHeaders().forEach(httpHeaders::add))
                        .bodyValue(wrapper)
                        .exchangeToMono(clientResponse -> clientResponse.bodyToMono(String.class))
                        .block();

        // Log API response
        StructuredLogger.Patterns.logPhonepeApiResponse(log, "PHONEPE_API_CALL",
                serviceConfig.getBaseUrl() + apiRequest.getEndpoint(), response,
                System.currentTimeMillis() - callStart, 200);

        return response;
    }

    public String makeGetRequest(String serviceName, String fullPath, Map<String, String> headers,
            String transactionId) {
        PaymentServiceConfig serviceConfig = commonService.getServiceConfig(serviceName);

        // Generate X-VERIFY for GET request
        String xVerify = GenerateXVerifyKey.generateXVerify(fullPath, serviceConfig.getSaltKey(),
                serviceConfig.getSaltIndex());

        // Create WebClient and make request
        WebClient webClient = webClientFactory.createWebClient(serviceConfig);
        long callStart = System.currentTimeMillis();

        String response = webClient.get()
                        .uri(serviceConfig.getBaseUrl() + fullPath)
                        .header("X-VERIFY", xVerify)
                        .header("Content-Type", "application/json")
                        .headers(httpHeaders -> headers.forEach(httpHeaders::add))
                        .exchangeToMono(clientResponse -> clientResponse.bodyToMono(String.class))
                        .block();

        // Log API response
        StructuredLogger.Patterns.logPhonepeApiResponse(log, "PHONEPE_API_GET_CALL",
                serviceConfig.getBaseUrl() + fullPath, response, System.currentTimeMillis() - callStart, 200);

        return response;
    }
}