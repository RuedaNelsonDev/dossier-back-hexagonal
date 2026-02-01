package com.dunewave.dossier.infrastructure.adapter.out.document;

import com.dunewave.dossier.domain.port.out.document.TemplateProcessorPort;
import org.apache.poi.xwpf.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class PoiTemplateProcessorAdapter implements TemplateProcessorPort {

    private static final Logger log = LoggerFactory.getLogger(PoiTemplateProcessorAdapter.class);
    private static final Pattern TAG_PATTERN = Pattern.compile("\\{\\{([^}]+)\\}\\}");

    @Override
    public byte[] processTemplate(byte[] templateContent,
                                   Map<String, String> textReplacements,
                                   Map<String, List<byte[]>> imageReplacements) {
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(templateContent);
             XWPFDocument document = new XWPFDocument(inputStream);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            processDocument(document, textReplacements, imageReplacements);

            document.write(outputStream);
            return outputStream.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Failed to process template", e);
        }
    }

    @Override
    public List<String> extractTags(byte[] templateContent) {
        Set<String> tags = new LinkedHashSet<>();

        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(templateContent);
             XWPFDocument document = new XWPFDocument(inputStream)) {

            for (XWPFParagraph paragraph : document.getParagraphs()) {
                extractTagsFromText(paragraph.getText(), tags);
            }

            for (XWPFTable table : document.getTables()) {
                for (XWPFTableRow row : table.getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        for (XWPFParagraph paragraph : cell.getParagraphs()) {
                            extractTagsFromText(paragraph.getText(), tags);
                        }
                    }
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to extract tags from template", e);
        }

        return new ArrayList<>(tags);
    }

    private void processDocument(XWPFDocument document,
                                  Map<String, String> textReplacements,
                                  Map<String, List<byte[]>> imageReplacements) {
        for (XWPFParagraph paragraph : document.getParagraphs()) {
            processParagraph(paragraph, textReplacements);
        }

        for (XWPFTable table : document.getTables()) {
            for (XWPFTableRow row : table.getRows()) {
                for (XWPFTableCell cell : row.getTableCells()) {
                    for (XWPFParagraph paragraph : cell.getParagraphs()) {
                        processParagraph(paragraph, textReplacements);
                    }
                }
            }
        }

        for (XWPFHeader header : document.getHeaderList()) {
            for (XWPFParagraph paragraph : header.getParagraphs()) {
                processParagraph(paragraph, textReplacements);
            }
        }

        for (XWPFFooter footer : document.getFooterList()) {
            for (XWPFParagraph paragraph : footer.getParagraphs()) {
                processParagraph(paragraph, textReplacements);
            }
        }
    }

    private void processParagraph(XWPFParagraph paragraph, Map<String, String> textReplacements) {
        List<XWPFRun> runs = paragraph.getRuns();
        if (runs == null || runs.isEmpty()) {
            return;
        }

        StringBuilder fullText = new StringBuilder();
        for (XWPFRun run : runs) {
            String text = run.getText(0);
            if (text != null) {
                fullText.append(text);
            }
        }

        String originalText = fullText.toString();
        String processedText = originalText;

        for (Map.Entry<String, String> entry : textReplacements.entrySet()) {
            String tag = "{{" + entry.getKey() + "}}";
            String value = entry.getValue() != null ? entry.getValue() : "";
            processedText = processedText.replace(tag, value);
        }

        if (!originalText.equals(processedText)) {
            for (int i = runs.size() - 1; i > 0; i--) {
                paragraph.removeRun(i);
            }

            if (!runs.isEmpty()) {
                XWPFRun firstRun = runs.get(0);
                firstRun.setText(processedText, 0);
            }
        }
    }

    private void extractTagsFromText(String text, Set<String> tags) {
        if (text == null || text.isEmpty()) {
            return;
        }

        Matcher matcher = TAG_PATTERN.matcher(text);
        while (matcher.find()) {
            tags.add(matcher.group(1));
        }
    }
}
