package com.dunewave.dossier.infrastructure.adapter.out.messaging;

import com.dunewave.dossier.infrastructure.config.properties.NatsProperties;
import io.nats.client.Connection;
import io.nats.client.Message;
import io.nats.client.Nats;
import io.nats.client.Options;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class NatsClient {

    private static final Logger log = LoggerFactory.getLogger(NatsClient.class);

    private final NatsProperties natsProperties;
    private Connection connection;

    public NatsClient(NatsProperties natsProperties) {
        this.natsProperties = natsProperties;
    }

    @PostConstruct
    public void connect() {
        log.info("Connecting to NATS server [url={}, connectionTimeout={}s]",
                natsProperties.getServerUrl(), natsProperties.getConnectionTimeoutSeconds());
        long startTime = System.currentTimeMillis();

        try {
            Options options = new Options.Builder()
                    .server(natsProperties.getServerUrl())
                    .connectionTimeout(Duration.ofSeconds(natsProperties.getConnectionTimeoutSeconds()))
                    .reconnectWait(Duration.ofSeconds(2))
                    .maxReconnects(-1)
                    .build();

            connection = Nats.connect(options);
            long duration = System.currentTimeMillis() - startTime;
            log.info("Connected to NATS server [url={}, duration={}ms]",
                    natsProperties.getServerUrl(), duration);
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.warn("Failed to connect to NATS server [url={}, duration={}ms, error={}]. NATS features will be unavailable.",
                    natsProperties.getServerUrl(), duration, e.getMessage());
        }
    }

    @PreDestroy
    public void disconnect() {
        if (connection != null) {
            try {
                log.info("Disconnecting from NATS server");
                connection.close();
                log.info("Disconnected from NATS server successfully");
            } catch (Exception e) {
                log.error("Error disconnecting from NATS [error={}]", e.getMessage(), e);
            }
        }
    }

    public Message request(String subject, byte[] data) {
        if (connection == null || connection.getStatus() != Connection.Status.CONNECTED) {
            log.error("NATS request failed - connection not available [subject={}]", subject);
            throw new IllegalStateException("NATS connection is not available");
        }

        log.debug("Sending NATS request [subject={}, dataSize={} bytes, timeout={}s]",
                subject, data.length, natsProperties.getRequestTimeoutSeconds());
        long startTime = System.currentTimeMillis();

        try {
            Duration timeout = Duration.ofSeconds(natsProperties.getRequestTimeoutSeconds());
            Message response = connection.request(subject, data, timeout);
            long duration = System.currentTimeMillis() - startTime;
            log.debug("NATS request completed [subject={}, responseSize={} bytes, duration={}ms]",
                    subject, response != null ? response.getData().length : 0, duration);
            return response;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("NATS request failed [subject={}, duration={}ms, error={}]",
                    subject, duration, e.getMessage(), e);
            throw new RuntimeException("NATS request failed for subject: " + subject, e);
        }
    }

    public void publish(String subject, byte[] data) {
        if (connection == null || connection.getStatus() != Connection.Status.CONNECTED) {
            log.error("NATS publish failed - connection not available [subject={}]", subject);
            throw new IllegalStateException("NATS connection is not available");
        }

        log.debug("Publishing to NATS [subject={}, dataSize={} bytes]", subject, data.length);

        try {
            connection.publish(subject, data);
            log.debug("Published to NATS successfully [subject={}]", subject);
        } catch (Exception e) {
            log.error("NATS publish failed [subject={}, error={}]", subject, e.getMessage(), e);
            throw new RuntimeException("NATS publish failed for subject: " + subject, e);
        }
    }

    public boolean isConnected() {
        boolean connected = connection != null && connection.getStatus() == Connection.Status.CONNECTED;
        log.trace("NATS connection status check [connected={}]", connected);
        return connected;
    }
}
