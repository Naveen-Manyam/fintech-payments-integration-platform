package com.phonepe.payment.paymentlink.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.phonepe.payment.common.dto.CommonConfig;
import com.phonepe.payment.common.entity.PaymentServiceConfig;
import com.phonepe.payment.common.service.CommonService;
import com.phonepe.payment.util.TrackExceptionService;
import reactor.core.publisher.Mono;
import com.phonepe.payment.paymentlink.constants.PaymentLinkResponseCode;
import com.phonepe.payment.paymentlink.entity.*;
import com.phonepe.payment.util.ApiException;
import com.phonepe.payment.paymentlink.repository.*;
import com.phonepe.payment.util.GenerateTransactionId;
import com.phonepe.payment.util.GenerateXVerifyKey;
import com.phonepe.payment.util.PhonePeWebClientFactory;
import com.phonepe.payment.util.StructuredLogger;
import lombok.extern.slf4j.Slf4j;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import java.time.LocalDateTime;
import java.util.*;
import com.phonepe.payment.common.constants.ServiceType;

@Service
@Slf4j
public class PaymentLinkServiceImpl implements PaymentLinkService {

    private static final String SERVICE_NAME = ServiceType.PAYMENT_LINK.name();

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PaymentLinkRequestRepository paymentLinkRequestRepository;
    @Autowired
    private PaymentLinkResponseRepository paymentLinkResponseRepository;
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
    @Transactional
    public ResponseEntity<?> initTransaction(PaymentLinkRequest paymentLinkRequest) {
        String transactionId = null;

        try {
            // Load configuration from database
            PaymentServiceConfig serviceConfig = commonService.getServiceConfig(SERVICE_NAME);
            CommonConfig config = serviceConfig.getConfig();

            String saltKey = serviceConfig.getSaltKey();
            String saltIndex = serviceConfig.getSaltIndex();
            String endpoint = config.getEndpoint();
            String baseUrl = serviceConfig.getBaseUrl();
            String numeric = serviceConfig.getNumericValue();
            Integer expiresIn = config.getExpiresIn();

            transactionId = GenerateTransactionId.generateTransactionId(numeric);
            String merchantOrderId = GenerateTransactionId.generateMerchantId(numeric);

            PaymentLinkRequest request = PaymentLinkRequest.builder()
                    .merchantId(paymentLinkRequest.getMerchantId())
                    .transactionId(transactionId)
                    .merchantOrderId(merchantOrderId)
                    .storeId(paymentLinkRequest.getStoreId())
                    .amount(paymentLinkRequest.getAmount())
                    .mobileNumber(paymentLinkRequest.getMobileNumber())
                    .message(paymentLinkRequest.getMessage())
                    .expiresIn(expiresIn)
                    .shortName(paymentLinkRequest.getShortName())
                    .subMerchantId(paymentLinkRequest.getSubMerchantId())
                    .provider(paymentLinkRequest.getProvider())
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

            StructuredLogger.Patterns.logPhonepeApiCall(log, "PAYMENT_LINK_INIT", baseUrl + endpoint,

                    wrapper, transactionId);

            WebClient webClient = webClientFactory.createWebClient(serviceConfig);

            long phonepeCallStart = System.currentTimeMillis();

            var response = webClient.post().uri(baseUrl + endpoint)

                    .header("X-VERIFY", xVerify)

                    .header("X-PROVIDER-ID", paymentLinkRequest.getProvider())

                    .header("Content-Type", "application/json")

                    .header("X-CALL-MODE", "POST")

                    .contentType(MediaType.APPLICATION_JSON)

                    .bodyValue(wrapper).exchangeToMono(clientResponse -> {

                        if (clientResponse.statusCode().isError()) {

                            return clientResponse.bodyToMono(String.class)

                                    .flatMap(errorBody -> Mono.error(new RuntimeException(

                                            "PhonePe API Error: HTTP " + clientResponse.statusCode() + " - "

                                                    + errorBody)));

                        }

                        return clientResponse.bodyToMono(String.class);

                    }).block();

            StructuredLogger.Patterns.logPhonepeApiResponse(log, "PAYMENT_LINK_INIT", baseUrl + endpoint,

                    response, System.currentTimeMillis() - phonepeCallStart, 200);

            if (response == null) {

                throw new ApiException(PaymentLinkResponseCode.INTERNAL_SERVER_ERROR.name(),

                        "Empty response from PhonePe");

            }

            paymentLinkRequestRepository.save(request);

            PaymentLinkResponse paymentLinkResponse = objectMapper.readValue(response, PaymentLinkResponse.class);

            if (paymentLinkResponse.getData() != null && paymentLinkResponse.getData().getMerchantOrderId() == null) {

                paymentLinkResponse.getData().setMerchantOrderId(merchantOrderId);

            }

            paymentLinkResponseRepository.save(paymentLinkResponse);

            return ResponseEntity.status(HttpStatus.OK).body(paymentLinkResponse);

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
}
