package com.phonepe.payment.staticqr.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.phonepe.payment.common.dto.CommonConfig;
import com.phonepe.payment.common.entity.PaymentServiceConfig;
import com.phonepe.payment.common.service.CommonService;
import com.phonepe.payment.staticqr.constants.StaticQRResponseCode;
import com.phonepe.payment.staticqr.entity.*;
import com.phonepe.payment.util.ApiException;
import com.phonepe.payment.staticqr.repository.StaticQRTransactionListRequestRepository;
import com.phonepe.payment.staticqr.repository.StaticQRTransactionListResponseRepository;
import com.phonepe.payment.staticqr.repository.StaticQRMetadataRequestRepository;
import com.phonepe.payment.staticqr.repository.StaticQRMetadataResponseRepository;
import com.phonepe.payment.util.GenerateXVerifyKey;
import com.phonepe.payment.util.StructuredLogger;
import com.phonepe.payment.util.PhonePeWebClientFactory;
import com.phonepe.payment.util.TrackExceptionService;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.*;
import com.phonepe.payment.common.constants.ServiceType;

@Service
@Slf4j
public class StaticQRServiceImpl implements StaticQRService {

        private static final String SERVICE_NAME = ServiceType.STATIC_QR.name();

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private StaticQRTransactionListRequestRepository staticQRTransactionListRequestRepository;
        @Autowired
        private StaticQRTransactionListResponseRepository staticQRTransactionListResponseRepository;
        @Autowired
        private StaticQRMetadataRequestRepository staticQRMetadataRequestRepository;
        @Autowired
        private StaticQRMetadataResponseRepository staticQRMetadataResponseRepository;
        @Autowired
        private TrackExceptionService trackExceptionService;
        @Autowired
        private PhonePeWebClientFactory webClientFactory;
        @Autowired
        private CommonService commonService;

        @Override
        public String convertToJson(Object obj) throws Exception {
                return objectMapper.writeValueAsString(obj);
        }

        @SuppressWarnings("null")
        @Override
        public ResponseEntity<?> getTransactionList(StaticQRTransactionListRequest staticQRTransactionListRequest) {

                try {
                        // Load configuration from database
                        PaymentServiceConfig serviceConfig = commonService.getServiceConfig(SERVICE_NAME);
                        CommonConfig config = serviceConfig.getConfig();

                        String saltKey = serviceConfig.getSaltKey();
                        String saltIndex = serviceConfig.getSaltIndex();
                        String endpoint = config.getEndpoint();
                        String baseUrl = serviceConfig.getBaseUrl();
                        String callback = serviceConfig.getCallbackUrl();

                        StaticQRTransactionListRequest request = StaticQRTransactionListRequest.builder()
                                        .merchantId(staticQRTransactionListRequest.getMerchantId())
                                        .provider(staticQRTransactionListRequest.getProvider())
                                        .size(staticQRTransactionListRequest.getSize())
                                        .storeId(staticQRTransactionListRequest.getStoreId())
                                        .startTimestamp(staticQRTransactionListRequest.getStartTimestamp())
                                        .createdAt(LocalDateTime.now())
                                        .build();

                        String jsonString = objectMapper.writeValueAsString(staticQRTransactionListRequest);
                        byte[] encodedBytes = Base64.getEncoder().encode(jsonString.getBytes());
                        String base64EncodedString = new String(encodedBytes);

                        String path = base64EncodedString + endpoint;
                        String xVerify = GenerateXVerifyKey.generateXVerify(path, saltKey, saltIndex);

                        Map<String, String> wrapper = new HashMap<>();
                        wrapper.put("request", base64EncodedString);

                        StructuredLogger.Patterns.logPhonepeApiCall(log, "STATIC_QR_GET_TRANSACTIONS",
                                        baseUrl + endpoint,
                                        wrapper, "STATIC_QR_" + System.currentTimeMillis());

                        WebClient webClient = webClientFactory.createWebClient(serviceConfig);
                        long phonepeCallStart = System.currentTimeMillis();
                        var response = webClient.post().uri(baseUrl + endpoint)
                                                        .header("X-VERIFY", xVerify)
                                                        .header("X-CALLBACK-URL", callback)
                                                        .header("X-CALL-MODE", "POST")
                                                        .header("Content-Type", "application/json")
                                                        .header("X-PROVIDER-ID",
                                                                        staticQRTransactionListRequest.getProvider())
                                                        .contentType(MediaType.APPLICATION_JSON)
                                                        .bodyValue(wrapper)
                                                        .exchangeToMono(clientResponse -> {
                                                                if (clientResponse.statusCode().isError()) {
                                                                        return clientResponse.bodyToMono(String.class)
                                                                                        .flatMap(errorBody -> Mono
                                                                                                        .error(new RuntimeException(
                                                                                                                        "PhonePe API Error: HTTP "
                                                                                                                                        + clientResponse.statusCode()
                                                                                                                                        + " - "
                                                                                                                                        + errorBody)));
                                                                }
                                                                return clientResponse.bodyToMono(String.class);
                                                        }).block();

                        StructuredLogger.Patterns.logPhonepeApiResponse(log, "STATIC_QR_GET_TRANSACTIONS",
                                        baseUrl + endpoint,
                                        response, System.currentTimeMillis() - phonepeCallStart, 200);

                        if (response == null) {
                                throw new ApiException(StaticQRResponseCode.INTERNAL_SERVER_ERROR.name(),
                                                "Empty response from PhonePe");
                        }

                        staticQRTransactionListRequestRepository.save(request);
                        StaticQRTransactionListResponse staticQRTransactionListResponse = objectMapper.readValue(
                                        response,
                                        StaticQRTransactionListResponse.class);
                        // StaticQRResponseCode responseCode = StaticQRResponseCode
                        // .fromString(staticQRTransactionListResponse.getCode());

                        staticQRTransactionListResponseRepository.save(staticQRTransactionListResponse);

                        return ResponseEntity.status(HttpStatus.OK).body(staticQRTransactionListResponse);
                } catch (JsonProcessingException e) {
                        trackExceptionService.logException(e, SERVICE_NAME);
                        throw ApiException.badRequest("Invalid request format: " + e.getMessage());
                } catch (org.springframework.web.reactive.function.client.WebClientException e) {
                        trackExceptionService.logException(e, SERVICE_NAME);
                        throw ApiException.serviceUnavailable("PhonePe service unavailable: " + e.getMessage());
                } catch (ApiException e) {
                        // Re-throw ApiException as is
                        throw e;
                } catch (Exception e) {
                        trackExceptionService.logException(e, SERVICE_NAME);
                        throw ApiException.internalError("Unexpected error: " + e.getMessage());
                }
        }

        @SuppressWarnings("null")
        @Override
        public ResponseEntity<?> getTransactionMetadata(StaticQRMetadataRequest request) {

                try {
                        // Load configuration from database
                        PaymentServiceConfig serviceConfig = commonService.getServiceConfig(SERVICE_NAME);
                        CommonConfig config = serviceConfig.getConfig();

                        String saltKey = serviceConfig.getSaltKey();
                        String saltIndex = serviceConfig.getSaltIndex();
                        String metadataEndpoint = config.getMetadataEndpoint();
                        String baseUrl = serviceConfig.getBaseUrl();

                        // Set creation timestamp
                        request.setCreatedAt(LocalDateTime.now());

                        // Convert request to JSON and encode
                        String jsonString = objectMapper.writeValueAsString(request);
                        byte[] encodedBytes = Base64.getEncoder().encode(jsonString.getBytes());
                        String base64EncodedString = new String(encodedBytes);

                        // Generate X-VERIFY header for metadata endpoint
                        String path = base64EncodedString + metadataEndpoint;
                        String xVerify = GenerateXVerifyKey.generateXVerify(path, saltKey, saltIndex);

                        // Create request wrapper
                        Map<String, String> wrapper = new HashMap<>();
                        wrapper.put("request", base64EncodedString);

                        StructuredLogger.Patterns.logPhonepeApiCall(log, "STATIC_QR_METADATA",
                                        baseUrl + metadataEndpoint, wrapper, request.getPhonepeTransactionId());

                        // Make API call to PhonePe
                        WebClient webClient = webClientFactory.createWebClient(serviceConfig);
                        long phonepeCallStart = System.currentTimeMillis();

                        var response = webClient.post().uri(baseUrl + metadataEndpoint)
                                                        .header("X-VERIFY", xVerify)
                                                        .header("Content-Type", "application/json")
                                                        .header("accept", "application/json")
                                                        .contentType(MediaType.APPLICATION_JSON)
                                                        .header("X-PROVIDER-ID", request.getProvider())
                                                        .bodyValue(wrapper)
                                                        .exchangeToMono(clientResponse -> {
                                                                if (clientResponse.statusCode().isError()) {
                                                                        return clientResponse.bodyToMono(String.class)
                                                                                        .flatMap(errorBody -> Mono
                                                                                                        .error(new RuntimeException(
                                                                                                                        "PhonePe API Error: HTTP "
                                                                                                                                        + clientResponse.statusCode()
                                                                                                                                        + " - "
                                                                                                                                        + errorBody)));
                                                                }
                                                                return clientResponse.bodyToMono(String.class);
                                                        }).block();

                        StructuredLogger.Patterns.logPhonepeApiResponse(log, "STATIC_QR_METADATA",
                                        baseUrl + metadataEndpoint, response,
                                        System.currentTimeMillis() - phonepeCallStart, 200);

                        staticQRMetadataRequestRepository.save(request);
                        StaticQRMetadataResponse metadataResponse = objectMapper.readValue(response,
                                        StaticQRMetadataResponse.class);
                        staticQRMetadataResponseRepository.save(metadataResponse);

                        return ResponseEntity.status(HttpStatus.OK).body(metadataResponse);

                } catch (JsonProcessingException e) {
                        trackExceptionService.logException(e, SERVICE_NAME);
                        throw ApiException.badRequest("Invalid request format: " + e.getMessage());
                } catch (org.springframework.web.reactive.function.client.WebClientException e) {
                        trackExceptionService.logException(e, SERVICE_NAME);
                        throw e;
                } catch (Exception e) {
                        trackExceptionService.logException(e, SERVICE_NAME);
                        throw ApiException.internalError("Unexpected error: " + e.getMessage());
                }
        }
}
