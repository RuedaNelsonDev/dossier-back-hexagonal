package com.dunewave.dossier.domain.service;

import com.dunewave.dossier.domain.model.document.TagType;
import com.dunewave.dossier.domain.model.process.ProcessPayload;
import com.dunewave.dossier.domain.port.out.messaging.TagResolverPort;
import com.dunewave.dossier.domain.port.out.messaging.TagResolverPort.TagResolutionRequest;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class TagResolutionService {

    public List<TagResolutionRequest> buildTextResolutionRequests(ProcessPayload payload) {
        log.debug("Building text resolution requests [sqlTagsCount={}]", payload.getSqlTags().size());
        List<TagResolutionRequest> requests = new ArrayList<>();

        payload.getSqlTags().forEach((tag, value) -> {
            log.trace("Adding SQL tag resolution request [tag={}]", tag);
            requests.add(new TagResolutionRequest(tag, value, TagType.SQL.name(), null));
        });

        log.debug("Built {} text resolution requests", requests.size());
        return requests;
    }

    public List<TagResolutionRequest> buildFileResolutionRequests(ProcessPayload payload) {
        log.debug("Building file resolution requests [imageTagsCount={}, pdfTagsCount={}]",
                payload.getImageTags().size(), payload.getPdfTags().size());
        List<TagResolutionRequest> requests = new ArrayList<>();

        payload.getImageTags().forEach((tag, value) -> {
            log.trace("Adding IMAGE tag resolution request [tag={}]", tag);
            requests.add(new TagResolutionRequest(tag, value, TagType.IMAGE.name(), null));
        });

        payload.getPdfTags().forEach((tag, value) -> {
            log.trace("Adding PDF tag resolution request [tag={}]", tag);
            requests.add(new TagResolutionRequest(tag, value, TagType.PDF.name(), null));
        });

        log.debug("Built {} file resolution requests", requests.size());
        return requests;
    }

    public Map<String, String> mergeTextReplacements(ProcessPayload payload,
                                                      Map<String, String> resolvedTags) {
        log.debug("Merging text replacements [textTagsCount={}, resolvedTagsCount={}]",
                payload.getTextTags().size(), resolvedTags.size());
        Map<String, String> merged = new HashMap<>(payload.getTextTags());
        merged.putAll(resolvedTags);
        log.debug("Merged {} total text replacements", merged.size());
        return merged;
    }

    public boolean hasUnresolvedTags(ProcessPayload payload) {
        boolean hasUnresolved = !payload.getSqlTags().isEmpty() ||
                !payload.getImageTags().isEmpty() ||
                !payload.getPdfTags().isEmpty();
        log.debug("Checking for unresolved tags [hasUnresolved={}, sqlTags={}, imageTags={}, pdfTags={}]",
                hasUnresolved, payload.getSqlTags().size(), payload.getImageTags().size(), payload.getPdfTags().size());
        return hasUnresolved;
    }
}
