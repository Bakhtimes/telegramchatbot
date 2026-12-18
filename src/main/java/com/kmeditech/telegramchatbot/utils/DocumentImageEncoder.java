package com.kmeditech.telegramchatbot.utils;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import javax.imageio.ImageIO;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.util.MimeType;

public class DocumentImageEncoder {

    private static final int RENDER_DPI = 150;
    private static final int MAX_PDF_PAGES = 1;

    public static List<String> encodeToBase64Images(byte[] fileBytes, MimeType mimeType) {
	if (fileBytes == null || fileBytes.length == 0) {
	    throw new IllegalArgumentException("File byte array cannot be empty");
	}
	if (mimeType == null) {
	    throw new IllegalArgumentException("MIME type cannot be null or blank");
	}

	String mimeString = mimeType.toString();
	if (mimeString.startsWith("image/")) {
	    return List.of(Base64.getEncoder().encodeToString(fileBytes));
	}

	if ("application/pdf".equalsIgnoreCase(mimeString)) {
	    return renderPdfToBase64Pngs(fileBytes);
	}

	throw new IllegalArgumentException("Unsupported MIME type: " + mimeString);
    }

    private static List<String> renderPdfToBase64Pngs(byte[] pdfBytes) {
	List<String> base64Pages = new ArrayList<>();

	try (PDDocument document = Loader.loadPDF(pdfBytes)) {
	    PDFRenderer renderer = new PDFRenderer(document);
	    int pagesToRender = Math.min(document.getNumberOfPages(), MAX_PDF_PAGES);

	    for (int page = 0; page < pagesToRender; page++) {
		BufferedImage image = renderer.renderImageWithDPI(page, RENDER_DPI);

		try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
		    ImageIO.write(image, "png", baos);
		    base64Pages.add(Base64.getEncoder().encodeToString(baos.toByteArray()));
		}
	    }
	} catch (IOException e) {
	    throw new RuntimeException("Failed to render PDF to images", e);
	}

	return base64Pages;
    }
}
