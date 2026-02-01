package com.dunewave.dossier.infrastructure.adapter.in.worker;

import com.dunewave.dossier.application.dto.result.ProcessingResult;
import com.dunewave.dossier.domain.model.process.DocumentProcess;
import com.dunewave.dossier.domain.model.process.ProcessStatus;
import com.dunewave.dossier.application.port.in.process.ProcessDocumentUseCase;
import com.dunewave.dossier.domain.port.out.persistence.DocumentProcessRepository;
import com.dunewave.dossier.infrastructure.config.properties.ProcessorProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@ConditionalOnProperty(name = "app.processor.worker-enabled", havingValue = "true", matchIfMissing = true)
public class QueueProcessorWorker {

    private static final Logger log = LoggerFactory.getLogger(QueueProcessorWorker.class);

    private final DocumentProcessRepository processRepository;
    private final ProcessDocumentUseCase processDocumentUseCase;
    private final ProcessorProperties processorProperties;
    private final AtomicInteger activeProcessCount = new AtomicInteger(0);

    public QueueProcessorWorker(DocumentProcessRepository processRepository,
                                 ProcessDocumentUseCase processDocumentUseCase,
                                 ProcessorProperties processorProperties) {
        this.processRepository = processRepository;
        this.processDocumentUseCase = processDocumentUseCase;
        this.processorProperties = processorProperties;
    }

    @Scheduled(fixedDelayString = "${app.processor.poll-interval-seconds:5}000")
    public void pollAndProcess() {
        if (activeProcessCount.get() >= processorProperties.getMaxConcurrentProcesses()) {
            log.debug("Max concurrent processes reached ({}), skipping poll",
                    processorProperties.getMaxConcurrentProcesses());
            return;
        }

        Optional<DocumentProcess> nextProcess = processRepository.findOldestByStatus(ProcessStatus.NEW);

        if (nextProcess.isEmpty()) {
            log.trace("No processes in queue");
            return;
        }

        DocumentProcess process = nextProcess.get();
        processDocument(process);
    }

    @Transactional
    public void processDocument(DocumentProcess process) {
        activeProcessCount.incrementAndGet();
        long startTime = System.currentTimeMillis();

        try {
            log.info("Starting document processing [processId={}, customerId={}, templateId={}, activeProcesses={}]",
                    process.getId(), process.getCustomer().getId(), process.getTemplate().getId(), activeProcessCount.get());

            process.start();
            processRepository.save(process);
            log.debug("Process status updated to PROCESSING [processId={}]", process.getId());

            ProcessingResult result = processDocumentUseCase.process(process);

            if (result.success()) {
                process.complete(result.storageKey(), result.storageLocation());
                long duration = System.currentTimeMillis() - startTime;
                log.info("Document processed successfully [processId={}, resultKey={}, size={} bytes, duration={}ms, processingTimeMs={}]",
                        process.getId(), result.storageKey(), result.fileSize(), duration, process.getProcessingTimeMs());
            } else {
                process.fail(result.errorMessage());
                long duration = System.currentTimeMillis() - startTime;
                log.error("Document processing failed [processId={}, error={}, duration={}ms]",
                        process.getId(), result.errorMessage(), duration);
            }

            processRepository.save(process);
            log.debug("Process status updated to {} [processId={}]", process.getStatus(), process.getId());

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("Unexpected error processing document [processId={}, duration={}ms, error={}]",
                    process.getId(), duration, e.getMessage(), e);

            process.fail("Unexpected error: " + e.getMessage());
            processRepository.save(process);

        } finally {
            int remaining = activeProcessCount.decrementAndGet();
            log.debug("Process completed [processId={}, remainingActiveProcesses={}]", process.getId(), remaining);
        }
    }

    public int getActiveProcessCount() {
        return activeProcessCount.get();
    }
}
