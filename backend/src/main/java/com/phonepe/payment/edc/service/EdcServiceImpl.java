package com.phonepe.payment.edc.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.phonepe.payment.common.dto.CommonConfig;
import com.phonepe.payment.common.entity.PaymentServiceConfig;
import com.phonepe.payment.common.service.CommonService;
import org.springframework.web.reactive.function.client.WebClientException;
import reactor.core.publisher.Mono;
import com.phonepe.payment.edc.entity.EdcCheckTransactionStatusRequest;
import com.phonepe.payment.edc.entity.EdcCheckTransactionStatusResponse;
import com.phonepe.payment.edc.entity.EdcInitializeTransactionRequest;
import com.phonepe.payment.edc.entity.EdcInitializeTransactionResponse;
import com.phonepe.payment.util.ApiException;
import com.phonepe.payment.edc.repository.EdcCheckTransactionStatusRequestRepository;
import com.phonepe.payment.edc.repository.EdcCheckTransactionStatusResponseRepository;
import com.phonepe.payment.edc.repository.EdcInitializeTransactionRequestRepository;
import com.phonepe.payment.edc.repository.EdcInitializeTransactionResponseRepository;
import com.phonepe.payment.util.GenerateTransactionId;
import com.phonepe.payment.util.GenerateXVerifyKey;
import com.phonepe.payment.util.StructuredLogger;
import com.phonepe.payment.util.PhonePeWebClientFactory;
import com.phonepe.payment.util.TrackExceptionService;
import lombok.extern.slf4j.Slf4j;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import java.time.LocalDateTime;
import java.util.*;
import com.phonepe.payment.common.constants.ServiceType;

@Service
@Slf4j
public class EdcServiceImpl implements EdcService {

        private static final String SERVICE_NAME = ServiceType.EDC.name();

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private EdcInitializeTransactionRequestRepository edcInitializeTransactionRequestRepository;
        @Autowired
        private EdcInitializeTransactionResponseRepository edcInitializeTransactionResponseRepository;
        @Autowired
        private EdcCheckTransactionStatusRequestRepository edcCheckTransactionStatusRequestRepository;
        @Autowired
        private EdcCheckTransactionStatusResponseRepository edcCheckTransactionStatusResponseRepository;
        @Autowired
        private TrackExceptionService trackExceptionService;
        @Autowired
        private PhonePeWebClientFactory webClientFactory;
        @Autowired
        private CommonService commonService;

        @SuppressWarnings("null")
        @Override
        @Transactional
        public ResponseEntity<?> initTransaction(EdcInitializeTransactionRequest edcInitializeTransactionRequest)
                        throws JsonProcessingException {
                String transactionId = null;

                try {
                        // Load configuration from database
                        PaymentServiceConfig serviceConfig = commonService.getServiceConfig(SERVICE_NAME);
                        CommonConfig config = serviceConfig.getConfig();

                        String saltKey = serviceConfig.getSaltKey();
                        String saltIndex = serviceConfig.getSaltIndex();
                        String endpoint = config.getEndpoint();
                        String baseUrl = serviceConfig.getBaseUrl();
                        String callback = serviceConfig.getCallbackUrl();
                        String numeric = serviceConfig.getNumericValue();

                        transactionId = GenerateTransactionId.generateTransactionId(numeric);
                        String merchantOrderId = GenerateTransactionId.generateMerchantId(numeric);

                        EdcInitializeTransactionRequest request = EdcInitializeTransactionRequest.builder()
                                        .merchantId(edcInitializeTransactionRequest.getMerchantId())
                                        .storeId(edcInitializeTransactionRequest.getStoreId())
                                        .orderId(merchantOrderId)
                                        .transactionId(transactionId)
                                        .amount(edcInitializeTransactionRequest.getAmount())
                                        .terminalId(edcInitializeTransactionRequest.getTerminalId())
                                        .integrationMappingType("ONE_TO_ONE")
                                        .paymentModes(Arrays.asList("CARD", "DQR"))
                                        .provider(edcInitializeTransactionRequest.getProvider())
                                        .timeAllowedForHandoverToTerminalSeconds(60)
                                        .createdAt(LocalDateTime.now()).build();

                        String jsonString = objectMapper.writeValueAsString(request);
                        byte[] encodedBytes = Base64.getEncoder().encode(jsonString.getBytes());
                        String base64EncodedString = new String(encodedBytes);

                        JSONObject params1 = new JSONObject();
                        params1.put("request", base64EncodedString);

                        String path = base64EncodedString + endpoint;
                        String xVerify = GenerateXVerifyKey.generateXVerify(path, saltKey, saltIndex);

                        Map<String, String> wrapper = new HashMap<>();
                        wrapper.put("request", base64EncodedString);

                        StructuredLogger.Patterns.logPhonepeApiCall(log, "EDC_INIT", baseUrl + endpoint,
                                        wrapper, transactionId);

                        WebClient webClient = webClientFactory.createWebClient(serviceConfig);
                        long phonepeCallStart = System.currentTimeMillis();
                        var response = webClient.post().uri(baseUrl + endpoint)
                                        .header("X-VERIFY", xVerify)
                                        .header("X-CALLBACK-URL", callback)
                                        .header("X-PROVIDER-ID",
                                                        edcInitializeTransactionRequest.getProvider())
                                        .header("Content-Type", "application/json")
                                        .header("X-CALL-MODE", "POST")
                                        .contentType(MediaType.APPLICATION_JSON).bodyValue(wrapper)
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

                        StructuredLogger.Patterns.logPhonepeApiResponse(log, "EDC_INIT", baseUrl + endpoint,
                                        response, System.currentTimeMillis() - phonepeCallStart, 200);

                        edcInitializeTransactionRequestRepository.save(request);

                        if (response == null) {
                                throw ApiException.internalError("Empty response from PhonePe");
                        }

                        EdcInitializeTransactionResponse edcInitializeTransactionResponse = objectMapper.readValue(
                                        response,
                                        EdcInitializeTransactionResponse.class);
                        // EdcResponseCode responseCode = EdcResponseCode
                        // .fromString(edcInitializeTransactionResponse.getCode());

                        edcInitializeTransactionResponseRepository.save(edcInitializeTransactionResponse);
                        return ResponseEntity.status(HttpStatus.OK).body(edcInitializeTransactionResponse);
                } catch (ApiException e) {
                        throw e;
                } catch (jakarta.validation.ConstraintViolationException
                                | org.springframework.dao.DataIntegrityViolationException
                                | WebClientException | JsonProcessingException e) {
                        // Let these exceptions bubble up to GlobalExceptionHandler
                        throw e;
                } catch (Exception e) {
                        trackExceptionService.logException(e);
                        throw ApiException.internalError("An unexpected error occurred while processing the request");
                }
        }

        @SuppressWarnings("null")
        @Override
        public ResponseEntity<?> checkPaymentStatus(EdcCheckTransactionStatusRequest request)
                        throws JsonProcessingException {
                try {
                        // Load configuration from database
                        PaymentServiceConfig serviceConfig = commonService.getServiceConfig(SERVICE_NAME);
                        CommonConfig config = serviceConfig.getConfig();

                        String saltKey = serviceConfig.getSaltKey();
                        String saltIndex = serviceConfig.getSaltIndex();
                        String checkPaymentStatusEndPoint = config.getCheckPaymentStatusEndPoint();
                        String checkPaymentStatusEndPointPath = config.getCheckPaymentStatusEndPointPath();
                        String baseUrl = serviceConfig.getBaseUrl();
                        String callback = serviceConfig.getCallbackUrl();

                        String path = checkPaymentStatusEndPoint + request.getMerchantId() + "/"
                                        + request.getTransactionId()
                                        + checkPaymentStatusEndPointPath;
                        String xVerify = GenerateXVerifyKey.generateXVerify(path, saltKey, saltIndex);
                        WebClient webClient = webClientFactory.createWebClient(serviceConfig);
                        var response = webClient.get().uri(baseUrl + path)
                                        .header("X-VERIFY", xVerify)
                                        .header("X-CALLBACK-URL", callback)
                                        .header("X-PROVIDER-ID", request.getProvider())
                                        .header("X-MERCHANT-ID", request.getMerchantId())
                                        .header("Content-Type", "application/json")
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

                        EdcCheckTransactionStatusRequest tx = EdcCheckTransactionStatusRequest
                                        .builder()
                                        .transactionId(request.getTransactionId())
                                        .merchantId(request.getMerchantId())
                                        .provider(request.getProvider())
                                        .checkedStatusAt(LocalDateTime.now()).build();
                        edcCheckTransactionStatusRequestRepository.save(tx);
                        EdcCheckTransactionStatusResponse edcCheckTransactionStatusResponse = objectMapper.readValue(
                                        response,
                                        EdcCheckTransactionStatusResponse.class);

                        edcCheckTransactionStatusResponseRepository.save(edcCheckTransactionStatusResponse);

                        return ResponseEntity.status(HttpStatus.OK).body(edcCheckTransactionStatusResponse);
                } catch (ApiException e) {
                        throw e;
                } catch (jakarta.validation.ConstraintViolationException
                                | org.springframework.dao.DataIntegrityViolationException
                                | WebClientException | JsonProcessingException e) {
                        // Let these exceptions bubble up to GlobalExceptionHandler
                        throw e;
                } catch (Exception e) {
                        trackExceptionService.logException(e);
                        throw ApiException.internalError("An unexpected error occurred while processing the request");
                }
        }

}
