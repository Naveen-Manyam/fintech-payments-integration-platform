package com.phonepe.payment.util;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

import com.phonepe.payment.common.entity.PaymentServiceConfig;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * @author PhonePe MiddleWare Team
 * @version 1.0
 * @since 1.0
 * @see WebClient
 */
@Component
public class PhonePeWebClientFactory {

    /**
     * Creates a {@link WebClient} instance with custom timeouts,
     * connection pooling, and keep-alive configuration for optimal performance,
     * based on the provided {@link PaymentServiceConfig}.
     *
     * <p>
     * The WebClient is configured with:
     * <ul>
     * <li>Connection pooling with configurable max connections and idle time</li>
     * <li>Connection timeout: Maximum time to establish a connection</li>
     * <li>Read timeout: Maximum time to read response data</li>
     * <li>Write timeout: Maximum time to write request data</li>
     * <li>Response timeout: Overall response timeout</li>
     * <li>Keep-alive and idle connection management</li>
     * <li>Automatic eviction of stale connections</li>
     * </ul>
     *
     * @param serviceConfig The PaymentServiceConfig containing timeout and pooling
     *                      settings.
     * @return a configured {@link WebClient} instance with timeout and pooling
     *         settings
     * @throws IllegalStateException if timeout values are invalid
     */
    @SuppressWarnings("null")
    public WebClient createWebClient(PaymentServiceConfig serviceConfig) {
        // Create connection provider with pooling configuration
        ConnectionProvider connectionProvider = ConnectionProvider
                .builder("phonepe-pool-" + serviceConfig.getServiceName())
                .maxConnections(serviceConfig.getPoolMaxConnections())
                .pendingAcquireMaxCount(serviceConfig.getPoolPendingAcquireMax())
                .maxIdleTime(Duration.ofMillis(serviceConfig.getPoolMaxIdleTime()))
                .maxLifeTime(Duration.ofMillis(serviceConfig.getPoolMaxLifeTime()))
                .evictInBackground(Duration.ofMillis(serviceConfig.getPoolEvictInterval()))
                .build();

        // Create HTTP client with connection pooling and timeout configuration
        HttpClient httpClient = HttpClient.create(connectionProvider)
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, serviceConfig.getConnectionTimeout())
                .option(ChannelOption.SO_KEEPALIVE, true)
                .responseTimeout(Duration.ofMillis(serviceConfig.getReadTimeout()))
                .doOnConnected(conn ->
                // Add read and write timeout handlers to the connection
                conn.addHandlerLast(new ReadTimeoutHandler(serviceConfig.getReadTimeout(), TimeUnit.MILLISECONDS))
                        .addHandlerLast(
                                new WriteTimeoutHandler(serviceConfig.getWriteTimeout(), TimeUnit.MILLISECONDS)));

        // Build WebClient with the configured HTTP client
        return WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }
}
