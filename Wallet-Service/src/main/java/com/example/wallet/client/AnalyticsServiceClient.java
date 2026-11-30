package com.example.wallet.client;

import com.example.wallet.dto.PaymentProcessingEvent;
import com.example.wallet.dto.WalletEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class AnalyticsServiceClient {
    private static final Logger log = LoggerFactory.getLogger(AnalyticsServiceClient.class);
    private final RestClient restClient;

    public AnalyticsServiceClient(@Value("${analytics.url:http://analytics-service}") String analyticsUrl) {
        this.restClient = RestClient.builder().baseUrl(analyticsUrl).build();
    }

    public void sendWalletEvent(WalletEvent event) {
        try {
            this.restClient.post().uri("/internal/events/wallets").body(event).retrieve().toBodilessEntity();
            log.debug("Sent wallet event to analytics: {} for wallet {}", event.eventType(), event.walletId());
        } catch (Exception e) {
            log.error("Failed to send wallet event to analytics: {}", e.getMessage());
        }
    }

    public void sendProcessingEvent(PaymentProcessingEvent event) {
        try {
            this.restClient.post().uri("/internal/events/processing").body(event).retrieve().toBodilessEntity();
            log.debug("Sent processing event to analytics: {} for transaction {}", event.status(), event.transactionId());
        } catch (Exception e) {
            log.error("Failed to send processing event to analytics: {}", e.getMessage());
        }
    }
}
