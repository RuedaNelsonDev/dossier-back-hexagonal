package com.dunewave.dossier.application.usecase.process;

import com.dunewave.dossier.application.dto.result.ProcessingResult;
import com.dunewave.dossier.domain.model.common.StorageLocation;
import com.dunewave.dossier.domain.model.document.Template;
import com.dunewave.dossier.domain.model.process.DocumentProcess;
import com.dunewave.dossier.domain.model.process.ProcessPayload;
import com.dunewave.dossier.application.port.in.process.ProcessDocumentUseCase;
import com.dunewave.dossier.domain.port.out.document.TemplateProcessorPort;
import com.dunewave.dossier.domain.port.out.messaging.TagResolverPort;
import com.dunewave.dossier.domain.port.out.messaging.TagResolverPort.TagResolutionRequest;
import com.dunewave.dossier.domain.port.out.storage.FileStoragePort;
import com.dunewave.dossier.domain.port.out.storage.TemplateStoragePort;
import com.dunewave.dossier.domain.port.out.config.StorageConfigPort;
import com.dunewave.dossier.domain.service.TagResolutionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ProcessDocumentUseCaseImpl implements ProcessDocumentUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProcessDocumentUseCaseImpl.class);

    private final FileStoragePort fileStoragePort;
    private final TemplateStoragePort templateStoragePort;
    private final TagResolverPort tagResolverPort;
    private final TemplateProcessorPort templateProcessorPort;
    private final TagResolutionService tagResolutionService;
    private final StorageConfigPort storageConfigPort;

    public ProcessDocumentUseCaseImpl(FileStoragePort fileStoragePort,
                                       TemplateStoragePort templateStoragePort,
                                       TagResolverPort tagResolverPort,
                                       TemplateProcessorPort templateProcessorPort,
                                       TagResolutionService tagResolutionService,
                                       StorageConfigPort storageConfigPort) {
        this.fileStoragePort = fileStoragePort;
        this.templateStoragePort = templateStoragePort;
        this.tagResolverPort = tagResolverPort;
        this.templateProcessorPort = templateProcessorPort;
        this.tagResolutionService = tagResolutionService;
        this.storageConfigPort = storageConfigPort;
    }

    @Override
    public ProcessingResult process(DocumentProcess process) {
        long startTime = System.currentTimeMillis();
        try {
            log.info("Starting document processing [processId={}, customerId={}, templateId={}]",
                    process.getId(), process.getCustomer().getId(), process.getTemplate().getId());

            log.debug("Downloading template [processId={}, templateS3Key={}]",
                    process.getId(), process.getTemplate().getS3Key());
            long downloadStart = System.currentTimeMillis();
            byte[] templateContent = downloadTemplate(process.getTemplate());
            log.debug("Template downloaded [processId={}, size={} bytes, duration={}ms]",
                    process.getId(), templateContent.length, System.currentTimeMillis() - downloadStart);

            ProcessPayload payload = process.getPayload();
            Map<String, String> textReplacements = new HashMap<>(payload.getTextTags());
            Map<String, List<byte[]>> imageReplacements = new HashMap<>();

            if (tagResolutionService.hasUnresolvedTags(payload)) {
                log.debug("Resolving tags [processId={}, sqlTags={}, imageTags={}, pdfTags={}]",
                        process.getId(), payload.getSqlTags().size(), payload.getImageTags().size(), payload.getPdfTags().size());

                List<TagResolutionRequest> textRequests = tagResolutionService.buildTextResolutionRequests(payload);
                if (!textRequests.isEmpty()) {
                    long resolveStart = System.currentTimeMillis();
                    Map<String, String> resolvedText = tagResolverPort.resolveTextTags(textRequests);
                    textReplacements = tagResolutionService.mergeTextReplacements(payload, resolvedText);
                    log.debug("Text tags resolved [processId={}, count={}, duration={}ms]",
                            process.getId(), resolvedText.size(), System.currentTimeMillis() - resolveStart);
                }

                List<TagResolutionRequest> fileRequests = tagResolutionService.buildFileResolutionRequests(payload);
                if (!fileRequests.isEmpty()) {
                    long resolveStart = System.currentTimeMillis();
                    imageReplacements = tagResolverPort.resolveFileTags(fileRequests);
                    log.debug("File tags resolved [processId={}, count={}, duration={}ms]",
                            process.getId(), imageReplacements.size(), System.currentTimeMillis() - resolveStart);
                }
            }

            log.debug("Processing template [processId={}, textReplacements={}, imageReplacements={}]",
                    process.getId(), textReplacements.size(), imageReplacements.size());
            long processStart = System.currentTimeMillis();
            byte[] processedContent = templateProcessorPort.processTemplate(
                    templateContent,
                    textReplacements,
                    imageReplacements
            );
            log.debug("Template processed [processId={}, outputSize={} bytes, duration={}ms]",
                    process.getId(), processedContent.length, System.currentTimeMillis() - processStart);

            String filename = generateFilename(process);
            String contentType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";

            log.debug("Uploading result [processId={}, filename={}]", process.getId(), filename);
            long uploadStart = System.currentTimeMillis();
            FileStoragePort.UploadResult uploadResult = fileStoragePort.upload(
                    processedContent,
                    filename,
                    contentType
            );
            log.debug("Result uploaded [processId={}, key={}, duration={}ms]",
                    process.getId(), uploadResult.key(), System.currentTimeMillis() - uploadStart);

            long totalDuration = System.currentTimeMillis() - startTime;
            log.info("Document processing completed [processId={}, resultKey={}, outputSize={} bytes, totalDuration={}ms]",
                    process.getId(), uploadResult.key(), processedContent.length, totalDuration);

            return ProcessingResult.success(
                    filename,
                    processedContent.length,
                    uploadResult.key(),
                    storageConfigPort.getDefaultLocation()
            );

        } catch (Exception e) {
            long totalDuration = System.currentTimeMillis() - startTime;
            log.error("Document processing failed [processId={}, duration={}ms, error={}]",
                    process.getId(), totalDuration, e.getMessage(), e);
            return ProcessingResult.failure(e.getMessage());
        }
    }

    private byte[] downloadTemplate(Template template) {
        if (template.isStoredInS3()) {
            return fileStoragePort.download(template.getS3Key());
        } else if (template.isStoredLocally()) {
            return templateStoragePort.loadLocally(template.getFileName());
        } else {
            throw new IllegalStateException("Template has no valid storage location");
        }
    }

    private String generateFilename(DocumentProcess process) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        return String.format("processed_%d_%s_%s.docx",
                process.getId(),
                timestamp,
                uniqueId);
    }
}
