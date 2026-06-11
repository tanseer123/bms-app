package com.bms.service.export;

import java.awt.Color;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts.FontName;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

public class PDFBoxElements {

	public void addRow(PDPageContentStream contentStream, GlobalSetting setting, int columns, float cellWidth,
			float cellHeight) throws Exception {
		float cellBorderWidth = 2;
		cellWidth = (setting.pageWidth / columns) - (columns-2 * cellBorderWidth);
		for (int i = 0; i < columns; i++) {
			contentStream.setNonStrokingColor(Color.LIGHT_GRAY);
			contentStream.addRect(setting.presentLeftXCordinate+setting.pageMargin, setting.presentTopYCordinate - cellHeight, cellWidth,
					cellHeight);
			contentStream.fill();
			setting.shiftXWithoutPadding(cellWidth + cellBorderWidth);
		}
	}

	public void addHeaderImage(PDPageContentStream contentStream, PDDocument document, GlobalSetting setting) throws Exception {
		float headerImageHeight = 110;
		PDImageXObject pdImage = PDImageXObject
				.createFromFile("C:\\Jagadish\\work\\projects\\BMS\\doc\\entity_full_1.png", document);
		contentStream.drawImage(pdImage, setting.presentLeftXCordinate,
				setting.presentTopYCordinate - headerImageHeight, setting.pageWidth, headerImageHeight);
		setting.shiftY(headerImageHeight);
	}
	
	public void addHeadingAndDate(PDPageContentStream contentStream, GlobalSetting setting) throws Exception {
		contentStream.beginText();
		contentStream.newLine();
		contentStream.newLineAtOffset((setting.getPageWidth()/2)-10, setting.presentTopYCordinate);
		PDFont font = new PDType1Font(FontName.COURIER);
		contentStream.setFont(font, 11);
		contentStream.setLeading(14.5f);
		contentStream.showText("Quotation");
		contentStream.newLine();
		contentStream.endText();
		setting.shiftY(10);
	}
}