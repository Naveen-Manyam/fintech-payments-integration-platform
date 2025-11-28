
package com.phonepe.payment.collect.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.phonepe.payment.common.entity.PaymentServiceConfig;
import com.phonepe.payment.common.service.CommonService;
import com.phonepe.payment.collect.entity.*;
import com.phonepe.payment.util.ApiException;
import com.phonepe.payment.collect.repository.*;
import com.phonepe.payment.util.GenerateTransactionId;
import com.phonepe.payment.util.GenerateXVerifyKey;
import com.phonepe.payment.util.StructuredLogger;
import com.phonepe.payment.util.PhonePeWebClientFactory;
import com.phonepe.payment.util.CommonServiceUtils;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import com.phonepe.payment.common.constants.ServiceType;

@Service
@Slf4j
public class CollectServiceImpl implements CollectService {

    private static final String SERVICE_NAME = ServiceType.COLLECT_CALL.name();

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CollectCallRequestRepository collectCallRequestRepository;

    @Autowired
    private CollectCallResponseRepository collectCallResponseRepository;

    @Autowired
    private PhonePeWebClientFactory webClientFactory;

    @Autowired
    private CommonServiceUtils commonServiceUtils;

    @Autowired
    private CommonService commonService;

    @Override
    public String convertToJson(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    @Override
    @SuppressWarnings("null")
    @Transactional
    public ResponseEntity<?> initiateCollectCall(CollectCallRequest request) {

        try {
            // Load configuration from database
            PaymentServiceConfig serviceConfig = commonService.getServiceConfig(SERVICE_NAME);
            com.phonepe.payment.common.dto.CommonConfig config = serviceConfig.getConfig();

            String saltKey = serviceConfig.getSaltKey();
            String saltIndex = serviceConfig.getSaltIndex();
            String baseUrl = serviceConfig.getBaseUrl();
            String callback = serviceConfig.getCallbackUrl();
            String numeric = serviceConfig.getNumericValue();
            String endpoint = config.getEndpoint();
            Integer expiresIn = config.getExpiresIn();

            String transactionId = GenerateTransactionId.generateTransactionId(numeric);
            String merchantOrderId = GenerateTransactionId.generateMerchantId(numeric);

            request.setTransactionId(transactionId);
            request.setMerchantOrderId(merchantOrderId);
            request.setExpiresIn(expiresIn);

            String jsonString = objectMapper.writeValueAsString(request);
            byte[] encodedBytes = Base64.getEncoder().encode(jsonString.getBytes());
            String base64EncodedString = new String(encodedBytes);
            String path = base64EncodedString + endpoint;

            Map<String, String> wrapper = new HashMap<>();
            wrapper.put("request", base64EncodedString);

            String xVerify;
            try {
                xVerify = GenerateXVerifyKey.generateXVerify(path, saltKey, saltIndex);
            } catch (Exception e) {
                throw ApiException.internalError("Failed to generate authentication key");
            }

            StructuredLogger.Patterns.logPhonepeApiCall(log, "COLLECT_CALL", baseUrl + endpoint,
                    wrapper, transactionId);

            long phonepeCallStart = System.currentTimeMillis();
            WebClient webClient = webClientFactory.createWebClient(serviceConfig);

            var response = webClient.post().uri(baseUrl + endpoint)
                    .header("X-VERIFY", xVerify)
                    .header("X-CALLBACK-URL", callback)
                    .header("Content-Type", "application/json")
                    .header("X-CALL-MODE", "POST")
                    .header("X-PROVIDER-ID", request.getProvider())
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(wrapper)
                    .exchangeToMono(clientResponse -> {
                        if (clientResponse.statusCode().isError()) {
                            return clientResponse.bodyToMono(String.class)
                                    .flatMap(errorBody -> Mono.error(new RuntimeException(
                                            "PhonePe API Error: HTTP " + clientResponse.statusCode() + " - "
                                                    + errorBody)));
                        }
                        return clientResponse.bodyToMono(String.class);
                    }).block();

            StructuredLogger.Patterns.logPhonepeApiResponse(log, "COLLECT_CALL",
                    baseUrl + endpoint, response,
                    System.currentTimeMillis() - phonepeCallStart, 200);

            collectCallRequestRepository.save(request);
            CollectCallResponse collectResponse = objectMapper.readValue(response, CollectCallResponse.class);

            if (collectResponse.getData() != null && collectResponse.getData().getMerchantOrderId() == null) {
                collectResponse.getData().setMerchantOrderId(merchantOrderId);
            }

            collectCallResponseRepository.save(collectResponse);
            return ResponseEntity.status(HttpStatus.OK).body(collectResponse);

        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw ApiException.internalError("Unexpected error during collect call: " + e.getMessage());
        }
    }
}
