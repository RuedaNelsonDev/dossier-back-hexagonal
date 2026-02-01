package com.dunewave.dossier.domain.port.out.document;

import java.util.List;
import java.util.Map;

public interface TemplateProcessorPort {

    byte[] processTemplate(
            byte[] templateContent,
            Map<String, String> textReplacements,
            Map<String, List<byte[]>> imageReplacements
    );

    List<String> extractTags(byte[] templateContent);
}
