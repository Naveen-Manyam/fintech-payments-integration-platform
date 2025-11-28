package com.phonepe.payment.common.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.phonepe.payment.common.dto.*;
import com.phonepe.payment.common.entity.*;
import com.phonepe.payment.common.repository.*;
import com.phonepe.payment.util.ApiException;
import com.phonepe.payment.dqr.constants.DqrResponseCode;
import com.phonepe.payment.util.TrackExceptionService;
import com.phonepe.payment.util.CommonServiceUtils;
import com.phonepe.payment.util.GenerateTransactionId;
import com.phonepe.payment.util.GenerateXVerifyKey;
import com.phonepe.payment.util.PhonePeWebClientFactory;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class CommonServiceImpl implements CommonService {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TrackExceptionService trackExceptionService;
    @Autowired
    private PhonePeWebClientFactory webClientFactory;
    @Autowired
    private CommonServiceUtils commonServiceUtils;

    @Autowired
    private StatusRequestRepository statusRequestRepository;
    @Autowired
    private StatusResponseRepository statusResponseRepository;
    @Autowired
    private CancelRequestRepository cancelRequestRepository;
    @Autowired
    private CancelResponseRepository cancelResponseRepository;
    @Autowired
    private RefundRequestRepository refundRequestRepository;
    @Autowired
    private RefundResponseRepository refundResponseRepository;
    @Autowired
    private CallbackRequestRepository callbackRequestRepository;
    @Autowired
    private CallbackResponseRepository callbackResponseRepository;
    @Autowired
    private PaymentServiceConfigRepository paymentServiceConfigRepository;

    private final Map<String, PaymentServiceConfig> serviceConfigCache = new ConcurrentHashMap<>();

    @PostConstruct
    @Override
    public void init() {
        List<PaymentServiceConfig> configs = paymentServiceConfigRepository.findAll();
        for (PaymentServiceConfig config : configs) {
            serviceConfigCache.put(config.getServiceName(), config);
        }
    }

    @Override
    public PaymentServiceConfig getServiceConfig(String serviceName) {
        return serviceConfigCache.computeIfAbsent(serviceName,
                s -> paymentServiceConfigRepository.findByServiceName(s)
                        .orElseThrow(() -> new RuntimeException("Configuration not found for service: " + s)));
    }

    @SuppressWarnings("null")
    @Override
    public ResponseEntity<CancelTransactionResponse> cancelTransaction(CancelTransactionRequest request) {

        try {
            PaymentServiceConfig serviceConfig = getServiceConfig(request.getServiceType().name());
            CommonConfig config = serviceConfig.getConfig();

            String cancelEndPoint = config.getCancelEndPoint();
            String cancelEndPointPath = config.getCancelEndPointPath();
            String baseUrl = serviceConfig.getBaseUrl();
            String saltKey = serviceConfig.getSaltKey();
            String saltIndex = serviceConfig.getSaltIndex();

            CancelRequest cancelRequestEntity = CancelRequest.builder()
                    .transactionId(request.getTransactionId())
                    .merchantId(request.getMerchantId())
                    .provider(request.getProvider())
                    .reason(request.getReason())
                    .serviceType(request.getServiceType().name())
                    .createdAt(LocalDateTime.now())
                    .build();
            cancelRequestRepository.save(cancelRequestEntity);

            String path = cancelEndPoint + request.getMerchantId() + "/" + request.getTransactionId()
                    + cancelEndPointPath;
            String xVerify = GenerateXVerifyKey.generateXVerify(path, saltKey, saltIndex);

            WebClient webClient = webClientFactory.createWebClient(serviceConfig);
            var response = webClient.post().uri(baseUrl + path)
                    .header("X-VERIFY", xVerify)
                    .header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                    .header("X-PROVIDER-ID", request.getProvider())
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .exchangeToMono(clientResponse -> {
                        if (clientResponse.statusCode().isError()) {
                            return clientResponse.bodyToMono(String.class)
                                    .flatMap(errorBody -> Mono.error(new RuntimeException(
                                            "PhonePe API Error: HTTP " + clientResponse.statusCode() + " - "
                                                    + errorBody)));
                        }
                        return clientResponse.bodyToMono(String.class);
                    }).block();

            if (response == null) {
                throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, DqrResponseCode.INTERNAL_SERVER_ERROR.name(),
                        "Empty response from PhonePe");
            }

            CancelTransactionResponse cancelTransactionResponse = objectMapper.readValue(response,
                    CancelTransactionResponse.class);

            CancelResponse cancelResponseEntity = CancelResponse.builder()
                    .success(cancelTransactionResponse.isSuccess())
                    .code(cancelTransactionResponse.getCode())
                    .message(cancelTransactionResponse.getMessage())
                    .serviceType(request.getServiceType().name())
                    .createdAt(LocalDateTime.now())
                    .build();
            cancelResponseRepository.save(cancelResponseEntity);

            return ResponseEntity.status(HttpStatus.OK).body(cancelTransactionResponse);
        } catch (Exception e) {
            commonServiceUtils.handleApiError(request.getServiceType().name(), e, request.getTransactionId(), "CANCEL",
                    log);
            return null; // This line will never be reached
        }
    }

    @SuppressWarnings("null")
    @Override
    public ResponseEntity<RefundTransactionResponse> refund(RefundTransactionRequest request) {

        try {
            PaymentServiceConfig serviceConfig = getServiceConfig(request.getServiceType());
            CommonConfig config = serviceConfig.getConfig();
            String refundEndPoint = config.getRefundEndPoint();
            String baseUrl = serviceConfig.getBaseUrl();
            String numeric = serviceConfig.getNumericValue();
            String callback = serviceConfig.getCallbackUrl();
            String transactionId = GenerateTransactionId.generateTransactionId(numeric);
            String saltKey = serviceConfig.getSaltKey();
            String saltIndex = serviceConfig.getSaltIndex();

            // Set IDs on the request object for external API serialization
            request.setTransactionId(transactionId);
            request.setMerchantTransactionId(transactionId);

            RefundRequest refundRequestEntity = RefundRequest.builder()
                    .transactionId(transactionId)
                    .merchantId(request.getMerchantId())
                    .originalTransactionId(request.getOriginalTransactionId())
                    .merchantOrderId(request.getMerchantOrderId())
                    .amount(request.getAmount()) // Amount is expected in paisa from the frontend
                    .message(request.getMessage())
                    .provider(request.getProvider())
                    .serviceType(request.getServiceType())
                    .createdAt(LocalDateTime.now())
                    .build();
            refundRequestRepository.save(refundRequestEntity);

            String jsonPayload = objectMapper.writeValueAsString(request);
            String base64Payload = Base64.getEncoder().encodeToString(jsonPayload.getBytes(StandardCharsets.UTF_8));
            String path = base64Payload + refundEndPoint;
            String xVerify = GenerateXVerifyKey.generateXVerify(path, saltKey, saltIndex);
            Map<String, String> wrapper = new HashMap<>();
            wrapper.put("request", base64Payload);

            WebClient webClient = webClientFactory.createWebClient(serviceConfig);
            var response = webClient.post().uri(baseUrl + refundEndPoint)
                    .header("X-VERIFY", xVerify)
                    .header("X-CALLBACK-URL", callback)
                    .header("X-PROVIDER-ID", request.getProvider())
                    .header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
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

            RefundTransactionResponse refundTransactionResponse = objectMapper.readValue(response,
                    RefundTransactionResponse.class);

            RefundResponse refundResponseEntity = RefundResponse.builder()
                    .code(refundTransactionResponse.getCode())
                    .message(refundTransactionResponse.getMessage())
                    .refundTransactionId(refundTransactionResponse.getData() != null
                            ? refundTransactionResponse.getData().getRefundTransactionId()
                            : null)
                    .merchantId(refundTransactionResponse.getData() != null
                            ? refundTransactionResponse.getData().getMerchantId()
                            : null)
                    .amount(refundTransactionResponse.getData() != null
                            ? refundTransactionResponse.getData().getAmount()
                            : 0.0)
                    .status(refundTransactionResponse.getData() != null
                            ? refundTransactionResponse.getData().getStatus()
                            : null)
                    .serviceType(request.getServiceType())
                    .createdAt(LocalDateTime.now())
                    .build();
            refundResponseRepository.save(refundResponseEntity);

            return ResponseEntity.status(HttpStatus.OK).body(refundTransactionResponse);
        } catch (Exception e) {
            commonServiceUtils.handleApiError(request.getServiceType(), e, request.getOriginalTransactionId(), "REFUND",
                    log);
            return null; // This line will never be reached
        }
    }

    @SuppressWarnings("null")
    @Override
    public ResponseEntity<CheckTransactionStatusResponse> checkPaymentStatus(CheckTransactionStatusRequest request)
            throws JsonProcessingException {

        try {
            PaymentServiceConfig serviceConfig = getServiceConfig(request.getServiceType().name());
            CommonConfig config = serviceConfig.getConfig();
            String checkPaymentStatusEndPoint = config.getCheckPaymentStatusEndPoint();
            String checkPaymentStatusEndPointPath = config.getCheckPaymentStatusEndPointPath();
            String baseUrl = serviceConfig.getBaseUrl();
            String callback = serviceConfig.getCallbackUrl();
            String saltKey = serviceConfig.getSaltKey();
            String saltIndex = serviceConfig.getSaltIndex();

            StatusRequest statusRequestEntity = StatusRequest.builder()
                    .transactionId(request.getTransactionId())
                    .merchantId(request.getMerchantId())
                    .provider(request.getProvider())
                    .serviceType(request.getServiceType().name())
                    .createdAt(LocalDateTime.now())
                    .build();
            statusRequestRepository.save(statusRequestEntity);

            String path = checkPaymentStatusEndPoint + request.getMerchantId() + "/" + request.getTransactionId()
                    + checkPaymentStatusEndPointPath;
            String xVerify = GenerateXVerifyKey.generateXVerify(path, saltKey, saltIndex);
            WebClient webClient = webClientFactory.createWebClient(serviceConfig);
            var response = webClient.get().uri(baseUrl + path)
                    .header("X-VERIFY", xVerify)
                    .header("X-CALLBACK-URL", callback)
                    .header("X-PROVIDER-ID", request.getProvider())
                    .header("X-MERCHANT-ID", request.getMerchantId())
                    .header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                    .exchangeToMono(clientResponse -> {
                        if (clientResponse.statusCode().isError()) {
                            return clientResponse.bodyToMono(String.class)
                                    .flatMap(errorBody -> Mono.error(new RuntimeException(
                                            "PhonePe API Error: HTTP " + clientResponse.statusCode() + " - "
                                                    + errorBody)));
                        }
                        return clientResponse.bodyToMono(String.class);
                    }).block();

            CheckTransactionStatusResponse checkTransactionStatusResponse = objectMapper.readValue(response,
                    CheckTransactionStatusResponse.class);

            StatusResponse statusResponseEntity = StatusResponse.builder()
                    .success(checkTransactionStatusResponse.isSuccess())
                    .code(checkTransactionStatusResponse.getCode())
                    .message(checkTransactionStatusResponse.getMessage())
                    .transactionId(checkTransactionStatusResponse.getData() != null
                            ? checkTransactionStatusResponse.getData().getTransactionId()
                            : null)
                    .merchantId(checkTransactionStatusResponse.getData() != null
                            ? checkTransactionStatusResponse.getData().getMerchantId()
                            : null)
                    .amount(checkTransactionStatusResponse.getData() != null
                            ? checkTransactionStatusResponse.getData().getAmount()
                            : null)
                    .paymentState(checkTransactionStatusResponse.getData() != null
                            ? checkTransactionStatusResponse.getData().getPaymentState()
                            : null)
                    .paymentInstrument(checkTransactionStatusResponse.getData() != null
                            && checkTransactionStatusResponse.getData().getPaymentInstrument() != null
                                    ? checkTransactionStatusResponse.getData().getPaymentInstrument().toString()
                                    : null)
                    .serviceType(request.getServiceType().name())
                    .createdAt(LocalDateTime.now())
                    .build();
            statusResponseRepository.save(statusResponseEntity);

            return ResponseEntity.status(HttpStatus.OK).body(checkTransactionStatusResponse);
        } catch (Exception e) {
            commonServiceUtils.handleApiError(request.getServiceType().name(), e, request.getTransactionId(),
                    "STATUS_CHECK", log);
            return null; // This line will never be reached as handleDqrApiError always throws
        }
    }

    @Override
    public void processCallback(CallbackRequest callBackRequest, String xVerifyHeader) {

        try {
            // Assuming 'dqr' is the service handling callbacks for now,
            // or we might need a way to determine the service dynamically.
            // For simplicity, hardcoding to 'dqr' service config for salt keys.
            PaymentServiceConfig serviceConfig = getServiceConfig("dqr"); // or determine dynamically
            String saltKeyForCallback = serviceConfig.getSaltKey();
            String saltIndexForCallback = serviceConfig.getSaltIndex();

            boolean xVerifyValid = validateXVerify(callBackRequest, xVerifyHeader, saltKeyForCallback,
                    saltIndexForCallback);

            callBackRequest.setXVerifyHeader(xVerifyHeader);
            callBackRequest.setXVerifyValid(xVerifyValid);
            callBackRequest.setCreatedAt(LocalDateTime.now());

            if (!xVerifyValid) {
                callBackRequest.setErrorMessage("X-VERIFY validation failed");
                callbackRequestRepository.save(callBackRequest);
                throw new SecurityException("Invalid X-VERIFY header");
            }
            callbackRequestRepository.save(callBackRequest);

            String decodedResponse = new String(Base64.getDecoder().decode(callBackRequest.getResponse()),
                    StandardCharsets.UTF_8);

            JsonNode responseJson = objectMapper.readTree(decodedResponse);
            CallbackResponse callbackResponse = extractCallbackResponse(responseJson, decodedResponse);
            callbackResponse.setCreatedAt(LocalDateTime.now());

            callbackResponseRepository.save(callbackResponse);

        } catch (SecurityException e) {
            throw e;
        } catch (Exception e) {
            trackExceptionService.logException(e);
            throw new RuntimeException("Callback processing failed: " + e.getMessage(), e);
        }
    }

    private boolean validateXVerify(CallbackRequest callBackRequest, String xVerifyHeader, String saltKey,
            String saltIndex) {
        try {
            String toHash = callBackRequest.getResponse() + saltKey;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(toHash.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1)
                    hexString.append('0');
                hexString.append(hex);
            }
            String expectedXVerify = hexString + "###" + saltIndex;
            boolean isValid = expectedXVerify.equals(xVerifyHeader);

            return isValid;
        } catch (NoSuchAlgorithmException e) {
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private CallbackResponse extractCallbackResponse(JsonNode responseJson, String rawJsonData)
            throws JsonProcessingException {
        CallbackResponse.CallbackResponseBuilder builder = CallbackResponse.builder()
                .rawJsonData(rawJsonData)
                .createdAt(LocalDateTime.now());

        if (responseJson.has("success")) {
            builder.success(responseJson.get("success").asBoolean());
        }
        if (responseJson.has("code")) {
            builder.code(responseJson.get("code").asText());
        }
        if (responseJson.has("message")) {
            builder.message(responseJson.get("message").asText());
        }

        JsonNode dataNode = responseJson.get("data");
        if (dataNode != null) {
            if (dataNode.has("transactionId")) {
                builder.transactionId(dataNode.get("transactionId").asText());
            }
            if (dataNode.has("merchantId")) {
                builder.merchantId(dataNode.get("merchantId").asText());
            }
            if (dataNode.has("providerReferenceId")) {
                builder.providerReferenceId(dataNode.get("providerReferenceId").asText());
            }
            if (dataNode.has("amount")) {
                builder.amount(dataNode.get("amount").asInt());
            }
            if (dataNode.has("paymentState")) {
                builder.paymentState(dataNode.get("paymentState").asText());
            }
            if (dataNode.has("payResponseCode")) {
                builder.payResponseCode(dataNode.get("payResponseCode").asText());
            }

            JsonNode transactionContextNode = dataNode.get("transactionContext");
            if (transactionContextNode != null) {
                Map<String, String> transactionContext = new HashMap<>();
                transactionContextNode.fields()
                        .forEachRemaining(entry -> transactionContext.put(entry.getKey(), entry.getValue().asText()));
                builder.transactionContext(transactionContext);
            }

            JsonNode paymentModesNode = dataNode.get("paymentModes");
            if (paymentModesNode != null && paymentModesNode.isArray()) {
                Map<String, String> paymentModes = new HashMap<>();
                for (int i = 0; i < paymentModesNode.size(); i++) {
                    JsonNode mode = paymentModesNode.get(i);
                    String modeType = mode.has("mode") ? mode.get("mode").asText() : "mode_" + i;
                    paymentModes.put(modeType, mode.toString());
                }
                builder.paymentModes(paymentModes);
            }
        }

        return builder.build();
    }
}
