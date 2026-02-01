package com.dunewave.dossier.infrastructure.adapter.out.document;

import com.dunewave.dossier.domain.port.out.document.PdfConverterPort;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

@Component
public class PdfBoxConverterAdapter implements PdfConverterPort {

    private static final Logger log = LoggerFactory.getLogger(PdfBoxConverterAdapter.class);

    @Override
    public List<byte[]> convertToImages(byte[] pdfContent, int dpi) {
        List<byte[]> images = new ArrayList<>();

        try (PDDocument document = Loader.loadPDF(pdfContent)) {
            PDFRenderer renderer = new PDFRenderer(document);
            int pageCount = document.getNumberOfPages();

            for (int i = 0; i < pageCount; i++) {
                BufferedImage image = renderer.renderImageWithDPI(i, dpi, ImageType.RGB);

                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                ImageIO.write(image, "PNG", outputStream);
                images.add(outputStream.toByteArray());

                log.debug("Converted PDF page {} to image", i + 1);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to convert PDF to images", e);
        }

        return images;
    }

    @Override
    public int getPageCount(byte[] pdfContent) {
        try (PDDocument document = Loader.loadPDF(pdfContent)) {
            return document.getNumberOfPages();
        } catch (Exception e) {
            throw new RuntimeException("Failed to get PDF page count", e);
        }
    }
}
