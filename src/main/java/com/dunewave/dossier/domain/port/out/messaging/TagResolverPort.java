package com.dunewave.dossier.domain.port.out.messaging;

import java.util.List;
import java.util.Map;

public interface TagResolverPort {

    Map<String, String> resolveTextTags(List<TagResolutionRequest> requests);

    Map<String, List<byte[]>> resolveFileTags(List<TagResolutionRequest> requests);

    record TagResolutionRequest(
            String tag,
            String value,
            String type,
            Map<String, Object> additionalData
    ) {}
}
