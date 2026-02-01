package com.dunewave.dossier.domain.service;

import com.dunewave.dossier.domain.model.document.DocumentTag;
import com.dunewave.dossier.domain.model.document.TagCustomization;
import com.dunewave.dossier.domain.model.document.TagType;
import com.dunewave.dossier.domain.model.process.ProcessPayload;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class PayloadBuilderService {

    public ProcessPayload build(List<DocumentTag> tags, List<TagCustomization> customizations) {
        log.debug("Building payload [tagsCount={}, customizationsCount={}]", tags.size(), customizations.size());
        ProcessPayload payload = new ProcessPayload();

        Map<Long, TagCustomization> customizationMap = customizations.stream()
                .collect(Collectors.toMap(
                        c -> c.getTag().getId(),
                        c -> c,
                        (existing, replacement) -> replacement
                ));

        int processedTags = 0;
        for (DocumentTag tag : tags) {
            if (!tag.isActive()) {
                log.trace("Skipping inactive tag [tagId={}, tag={}]", tag.getId(), tag.getTag());
                continue;
            }

            String effectiveValue = getEffectiveValue(tag, customizationMap.get(tag.getId()));
            log.trace("Processing tag [tag={}, type={}, hasCustomization={}]",
                    tag.getTag(), tag.getType(), customizationMap.containsKey(tag.getId()));

            switch (tag.getType()) {
                case STATIC -> payload.addTextTag(tag.getTag(), effectiveValue);
                case SQL -> payload.addSqlTag(tag.getTag(), effectiveValue);
                case IMAGE -> payload.addImageTag(tag.getTag(), effectiveValue);
                case PDF -> payload.addPdfTag(tag.getTag(), effectiveValue);
            }
            processedTags++;
        }

        log.debug("Payload built [processedTags={}, textTags={}, sqlTags={}, imageTags={}, pdfTags={}]",
                processedTags, payload.getTextTags().size(), payload.getSqlTags().size(),
                payload.getImageTags().size(), payload.getPdfTags().size());
        return payload;
    }

    private String getEffectiveValue(DocumentTag tag, TagCustomization customization) {
        if (customization != null && customization.isActive()) {
            String customValue = customization.getCustomValue();
            if (customValue != null && !customValue.isBlank()) {
                log.trace("Using custom value for tag [tag={}, customizationId={}]", tag.getTag(), customization.getId());
                return customValue;
            }
        }
        return tag.getEffectiveValue();
    }

    public ProcessPayload buildWithOverrides(List<DocumentTag> tags,
                                              List<TagCustomization> customizations,
                                              Map<String, String> overrides) {
        log.debug("Building payload with overrides [tagsCount={}, customizationsCount={}, overridesCount={}]",
                tags.size(), customizations.size(), overrides != null ? overrides.size() : 0);

        ProcessPayload basePayload = build(tags, customizations);

        if (overrides != null && !overrides.isEmpty()) {
            int appliedOverrides = 0;
            for (Map.Entry<String, String> override : overrides.entrySet()) {
                String tagName = override.getKey();
                String value = override.getValue();

                DocumentTag matchingTag = tags.stream()
                        .filter(t -> t.getTag().equals(tagName))
                        .findFirst()
                        .orElse(null);

                if (matchingTag != null) {
                    log.trace("Applying override [tag={}, type={}]", tagName, matchingTag.getType());
                    switch (matchingTag.getType()) {
                        case STATIC -> basePayload.addTextTag(tagName, value);
                        case SQL -> basePayload.addSqlTag(tagName, value);
                        case IMAGE -> basePayload.addImageTag(tagName, value);
                        case PDF -> basePayload.addPdfTag(tagName, value);
                    }
                    appliedOverrides++;
                } else {
                    log.trace("Override tag not found [tag={}]", tagName);
                }
            }
            log.debug("Applied {} of {} overrides", appliedOverrides, overrides.size());
        }

        return basePayload;
    }
}
