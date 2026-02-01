package com.dunewave.dossier.domain.port.out.document;

import java.util.List;

public interface PdfConverterPort {

    List<byte[]> convertToImages(byte[] pdfContent, int dpi);

    int getPageCount(byte[] pdfContent);
}
