package com.dunewave.dossier.domain.model.process;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProcessPayload {
    private Map<String, String> textTags;
    private Map<String, String> sqlTags;
    private Map<String, String> imageTags;
    private Map<String, String> pdfTags;
    private Map<String, Object> additionalData;

    public ProcessPayload() {
        this.textTags = new HashMap<>();
        this.sqlTags = new HashMap<>();
        this.imageTags = new HashMap<>();
        this.pdfTags = new HashMap<>();
        this.additionalData = new HashMap<>();
    }

    public ProcessPayload(Map<String, String> textTags, Map<String, String> sqlTags,
                          Map<String, String> imageTags, Map<String, String> pdfTags,
                          Map<String, Object> additionalData) {
        this.textTags = textTags != null ? new HashMap<>(textTags) : new HashMap<>();
        this.sqlTags = sqlTags != null ? new HashMap<>(sqlTags) : new HashMap<>();
        this.imageTags = imageTags != null ? new HashMap<>(imageTags) : new HashMap<>();
        this.pdfTags = pdfTags != null ? new HashMap<>(pdfTags) : new HashMap<>();
        this.additionalData = additionalData != null ? new HashMap<>(additionalData) : new HashMap<>();
    }

    public void addTextTag(String tag, String value) {
        this.textTags.put(tag, value);
    }

    public void addSqlTag(String tag, String query) {
        this.sqlTags.put(tag, query);
    }

    public void addImageTag(String tag, String value) {
        this.imageTags.put(tag, value);
    }

    public void addPdfTag(String tag, String value) {
        this.pdfTags.put(tag, value);
    }

    public void addAdditionalData(String key, Object value) {
        this.additionalData.put(key, value);
    }

    public Map<String, String> getAllTextBasedTags() {
        Map<String, String> all = new HashMap<>(textTags);
        all.putAll(sqlTags);
        return Collections.unmodifiableMap(all);
    }

    public Map<String, String> getAllFileTags() {
        Map<String, String> all = new HashMap<>(imageTags);
        all.putAll(pdfTags);
        return Collections.unmodifiableMap(all);
    }

    public boolean hasTagsRequiringResolution() {
        return !sqlTags.isEmpty() || !imageTags.isEmpty() || !pdfTags.isEmpty();
    }

    public Map<String, String> getTextTags() {
        return Collections.unmodifiableMap(textTags);
    }

    public void setTextTags(Map<String, String> textTags) {
        this.textTags = textTags != null ? new HashMap<>(textTags) : new HashMap<>();
    }

    public Map<String, String> getSqlTags() {
        return Collections.unmodifiableMap(sqlTags);
    }

    public void setSqlTags(Map<String, String> sqlTags) {
        this.sqlTags = sqlTags != null ? new HashMap<>(sqlTags) : new HashMap<>();
    }

    public Map<String, String> getImageTags() {
        return Collections.unmodifiableMap(imageTags);
    }

    public void setImageTags(Map<String, String> imageTags) {
        this.imageTags = imageTags != null ? new HashMap<>(imageTags) : new HashMap<>();
    }

    public Map<String, String> getPdfTags() {
        return Collections.unmodifiableMap(pdfTags);
    }

    public void setPdfTags(Map<String, String> pdfTags) {
        this.pdfTags = pdfTags != null ? new HashMap<>(pdfTags) : new HashMap<>();
    }

    public Map<String, Object> getAdditionalData() {
        return Collections.unmodifiableMap(additionalData);
    }

    public void setAdditionalData(Map<String, Object> additionalData) {
        this.additionalData = additionalData != null ? new HashMap<>(additionalData) : new HashMap<>();
    }
}
