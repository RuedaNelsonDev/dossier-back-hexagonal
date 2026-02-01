package com.dunewave.dossier.infrastructure.adapter.out.messaging;

import com.dunewave.dossier.domain.port.out.messaging.TagResolverPort;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.nats.client.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class NatsTagResolverAdapter implements TagResolverPort {

    private static final Logger log = LoggerFactory.getLogger(NatsTagResolverAdapter.class);
    private static final String TEXT_RESOLVE_SUBJECT = "dossier.tags.resolve.text";
    private static final String FILE_RESOLVE_SUBJECT = "dossier.tags.resolve.file";

    private final NatsClient natsClient;
    private final ObjectMapper objectMapper;

    public NatsTagResolverAdapter(NatsClient natsClient, ObjectMapper objectMapper) {
        this.natsClient = natsClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public Map<String, String> resolveTextTags(List<TagResolutionRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            log.debug("No text tag resolution requests to process");
            return Collections.emptyMap();
        }

        if (!natsClient.isConnected()) {
            log.warn("NATS is not connected. Returning empty map for text tag resolution [requestCount={}]", requests.size());
            return Collections.emptyMap();
        }

        log.debug("Resolving text tags via NATS [requestCount={}]", requests.size());
        long startTime = System.currentTimeMillis();
        Map<String, String> results = new HashMap<>();
        int successCount = 0;
        int failCount = 0;

        for (TagResolutionRequest request : requests) {
            try {
                log.trace("Resolving text tag [tag={}, type={}]", request.tag(), request.type());
                byte[] requestData = objectMapper.writeValueAsBytes(request);
                Message response = natsClient.request(TEXT_RESOLVE_SUBJECT, requestData);

                if (response != null && response.getData() != null) {
                    Map<String, String> resolved = objectMapper.readValue(
                            response.getData(),
                            new TypeReference<Map<String, String>>() {}
                    );
                    results.putAll(resolved);
                    successCount++;
                    log.trace("Text tag resolved [tag={}, resultCount={}]", request.tag(), resolved.size());
                }
            } catch (Exception e) {
                failCount++;
                log.error("Failed to resolve text tag [tag={}, error={}]", request.tag(), e.getMessage(), e);
            }
        }

        long duration = System.currentTimeMillis() - startTime;
        log.debug("Text tag resolution completed [requestCount={}, successCount={}, failCount={}, resultCount={}, duration={}ms]",
                requests.size(), successCount, failCount, results.size(), duration);
        return results;
    }

    @Override
    public Map<String, List<byte[]>> resolveFileTags(List<TagResolutionRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            log.debug("No file tag resolution requests to process");
            return Collections.emptyMap();
        }

        if (!natsClient.isConnected()) {
            log.warn("NATS is not connected. Returning empty map for file tag resolution [requestCount={}]", requests.size());
            return Collections.emptyMap();
        }

        log.debug("Resolving file tags via NATS [requestCount={}]", requests.size());
        long startTime = System.currentTimeMillis();
        Map<String, List<byte[]>> results = new HashMap<>();
        int successCount = 0;
        int failCount = 0;

        for (TagResolutionRequest request : requests) {
            try {
                log.trace("Resolving file tag [tag={}, type={}]", request.tag(), request.type());
                byte[] requestData = objectMapper.writeValueAsBytes(request);
                Message response = natsClient.request(FILE_RESOLVE_SUBJECT, requestData);

                if (response != null && response.getData() != null) {
                    FileResolutionResponse resolved = objectMapper.readValue(
                            response.getData(),
                            FileResolutionResponse.class
                    );

                    if (resolved.files != null && !resolved.files.isEmpty()) {
                        List<byte[]> fileContents = new ArrayList<>();
                        long totalSize = 0;
                        for (String base64Content : resolved.files) {
                            byte[] decoded = Base64.getDecoder().decode(base64Content);
                            fileContents.add(decoded);
                            totalSize += decoded.length;
                        }
                        results.put(request.tag(), fileContents);
                        successCount++;
                        log.trace("File tag resolved [tag={}, fileCount={}, totalSize={} bytes]",
                                request.tag(), fileContents.size(), totalSize);
                    }
                }
            } catch (Exception e) {
                failCount++;
                log.error("Failed to resolve file tag [tag={}, error={}]", request.tag(), e.getMessage(), e);
            }
        }

        long duration = System.currentTimeMillis() - startTime;
        log.debug("File tag resolution completed [requestCount={}, successCount={}, failCount={}, resultCount={}, duration={}ms]",
                requests.size(), successCount, failCount, results.size(), duration);
        return results;
    }

    private static class FileResolutionResponse {
        public String tag;
        public List<String> files;
    }
}
