package com.phonepe.payment.dqr.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.phonepe.payment.common.dto.CommonConfig;
import com.phonepe.payment.common.entity.PaymentServiceConfig;
import com.phonepe.payment.common.service.CommonService;
import com.phonepe.payment.dqr.constants.DqrResponseCode;
import com.phonepe.payment.dqr.entity.DqrInitializeTransactionRequest;
import com.phonepe.payment.dqr.entity.DqrInitializeTransactionResponse;
import com.phonepe.payment.util.ApiException;
import com.phonepe.payment.dqr.repository.DqrInitializeTransactionRequestRepository;
import com.phonepe.payment.dqr.repository.DqrInitializeTransactionResponseRepository;
import com.phonepe.payment.util.TrackExceptionService;
import com.phonepe.payment.util.CommonServiceUtils;
import com.phonepe.payment.util.GenerateTransactionId;
import com.phonepe.payment.util.GenerateXVerifyKey;
import com.phonepe.payment.util.PhonePeWebClientFactory;
import com.phonepe.payment.util.StructuredLogger;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import reactor.core.publisher.Mono;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import com.phonepe.payment.common.constants.ServiceType;

@Service
@Slf4j
public class DqrServiceImpl implements DqrService {

    private static final String SERVICE_NAME = ServiceType.DYNAMIC_QR.name();

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DqrInitializeTransactionRequestRepository dqrInitializeTransactionRequestRepository;

    @Autowired
    private DqrInitializeTransactionResponseRepository dqrInitializeTransactionResponseRepository;
    @Autowired
    private TrackExceptionService trackExceptionService;
    @Autowired
    private PhonePeWebClientFactory webClientFactory;
    @Autowired
    private CommonService commonService;

    @SuppressWarnings("null")
    @Override
    @Transactional
    public ResponseEntity<?> initTransaction(DqrInitializeTransactionRequest dqrInitializeTransactionRequest) {
        String transactionId = null;
        try {
            PaymentServiceConfig serviceConfig = commonService.getServiceConfig(ServiceType.DYNAMIC_QR.name());
            CommonConfig config = serviceConfig.getConfig();
            String endpoint = config.getEndpoint();
            Integer expiresIn = config.getExpiresIn();
            String baseUrl = serviceConfig.getBaseUrl();
            String callback = serviceConfig.getCallbackUrl();
            String numeric = serviceConfig.getNumericValue();
            String saltKey = serviceConfig.getSaltKey();
            String saltIndex = serviceConfig.getSaltIndex();

            transactionId = GenerateTransactionId.generateTransactionId(numeric);
            String merchantOrderId = GenerateTransactionId.generateMerchantId(numeric);

            DqrInitializeTransactionRequest request = DqrInitializeTransactionRequest.builder()
                    .merchantId(dqrInitializeTransactionRequest.getMerchantId())
                    .transactionId(transactionId)
                    .merchantOrderId(merchantOrderId)
                    .amount(dqrInitializeTransactionRequest.getAmount())
                    .expiresIn(expiresIn)
                    .storeId(dqrInitializeTransactionRequest.getStoreId())
                    .provider(dqrInitializeTransactionRequest.getProvider())
                    .createdAt(LocalDateTime.now()).build();

            String jsonString = objectMapper.writeValueAsString(request);
            byte[] encodedBytes = Base64.getEncoder().encode(jsonString.getBytes());
            String base64EncodedString = new String(encodedBytes);

            String path = base64EncodedString + endpoint;
            String xVerify = GenerateXVerifyKey.generateXVerify(path, saltKey, saltIndex);

            Map<String, String> wrapper = new HashMap<>();
            wrapper.put("request", base64EncodedString);

            StructuredLogger.Patterns.logPhonepeApiCall(log, "DQR_INIT", baseUrl + endpoint,
                    wrapper, transactionId);

            WebClient webClient = webClientFactory.createWebClient(serviceConfig);
            long phonepeCallStart = System.currentTimeMillis();
            var response = webClient.post().uri(baseUrl + endpoint)
                    .header("X-VERIFY", xVerify)
                    .header("X-CALLBACK-URL", callback)
                    .header("Content-Type", "application/json")
                    .header("X-CALL-MODE", "POST")
                    .header("X-PROVIDER-ID", dqrInitializeTransactionRequest.getProvider())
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

            StructuredLogger.Patterns.logPhonepeApiResponse(log, "DQR_INIT", baseUrl + endpoint,
                    response, System.currentTimeMillis() - phonepeCallStart, 200);

            if (response == null) {
                throw new ApiException(DqrResponseCode.INTERNAL_SERVER_ERROR.name(), "Empty response from PhonePe");
            }

            dqrInitializeTransactionRequestRepository.save(request);
            DqrInitializeTransactionResponse initializeTransactionResponse = objectMapper.readValue(response,
                    DqrInitializeTransactionResponse.class);
            // DqrResponseCode responseCode =
            // DqrResponseCode.fromString(initializeTransactionResponse.getCode());

            dqrInitializeTransactionResponseRepository.save(initializeTransactionResponse);

            byte[] imageData = generateQrImage(initializeTransactionResponse.getData().getQrString());

            HttpHeaders headers = new HttpHeaders();
            headers.set("transactionId", initializeTransactionResponse.getData().getTransactionId());
            headers.set("merchantOrderId", merchantOrderId);
            return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG)
                    .headers(headers)
                    .body(imageData);
        } catch (JsonProcessingException e) {
            trackExceptionService.logException(e, SERVICE_NAME);
            throw ApiException.badRequest("Invalid request format: " + e.getMessage());
        } catch (WebClientException e) {
            trackExceptionService.logException(e, SERVICE_NAME);
            throw ApiException.serviceUnavailable("PhonePe service unavailable: " + e.getMessage());
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            trackExceptionService.logException(e, SERVICE_NAME);
            throw ApiException.internalError("Unexpected error during QR initialization: " + e.getMessage());
        }
    }

    @Override
    public byte[] generateQrImage(String qrString) {
        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(qrString, BarcodeFormat.QR_CODE, 500, 500);

            try (ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream()) {
                MatrixToImageWriter.writeToStream(bitMatrix, "JPEG", pngOutputStream);
                byte[] imageData = pngOutputStream.toByteArray();
                return imageData;
            }
        } catch (WriterException e) {
            trackExceptionService.logException(e, SERVICE_NAME);
            throw ApiException.internalError("QR code generation failed: " + e.getMessage());
        } catch (IOException e) {
            trackExceptionService.logException(e, SERVICE_NAME);
            throw ApiException.internalError("QR image generation failed: " + e.getMessage());
        } catch (Exception e) {
            trackExceptionService.logException(e, SERVICE_NAME);
            throw ApiException.internalError("Unexpected QR generation error: " + e.getMessage());
        }
    }
}
