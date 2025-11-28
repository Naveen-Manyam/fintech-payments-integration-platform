package com.phonepe.payment.util;

import org.springframework.context.annotation.Configuration;

import java.security.SecureRandom;

/**
 *
 * @author Naveen Manyam
 * @version 1.0
 * @since 1.0
 * @see SecureRandom
 */
@Configuration
public class GenerateTransactionId {

    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generateTransactionId(String numeric) {
        // Add last 8 digits of current timestamp (8 chars)
        long timestamp = System.currentTimeMillis();
        String timestampStr = String.valueOf(timestamp);
        String timestampPart = timestampStr.substring(timestampStr.length() - 8);

        // Generate 6-digit random number (6 chars)
        int randomPart = RANDOM.nextInt(1000000); // 0 to 999999

        // Format: TX + 8-digit timestamp + 6-digit random = 16 chars total
        return String.format("TX%s%06d", timestampPart, randomPart);
    }

    public static String generateMerchantId(String numeric) {
        // Add last 8 digits of current timestamp (8 chars)
        long timestamp = System.currentTimeMillis();
        String timestampStr = String.valueOf(timestamp);
        String timestampPart = timestampStr.substring(timestampStr.length() - 8);

        // Generate 6-digit random number (6 chars)
        int randomPart = RANDOM.nextInt(1000000); // 0 to 999999

        // Format: TX + 8-digit timestamp + 6-digit random = 16 chars total
        return String.format("MO%s%06d", timestampPart, randomPart);
    }
}
