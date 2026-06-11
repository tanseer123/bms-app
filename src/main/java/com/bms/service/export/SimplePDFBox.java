package com.bms.service.export;

import java.awt.Color;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts.FontName;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

public class SimplePDFBox {

	

	public static void main(String[] args) {
		try {

			PDDocument document = new PDDocument();

			PDPage page = new PDPage();
			document.addPage(page);			
			GlobalSetting setting = new GlobalSetting(page.getCropBox());
			
			PDPageContentStream contentStream = new PDPageContentStream(document, page);



			float headerImageHeight = 110;
			PDImageXObject pdImage = PDImageXObject
					.createFromFile("C:\\Users\\SuriJ\\OneDrive - Calyx\\Documents\\1\\header.png", document);
			contentStream.drawImage(pdImage, setting.presentLeftXCordinate, setting.presentTopYCordinate - headerImageHeight, setting.pageWidth, headerImageHeight);
			setting.shiftY(headerImageHeight);

			contentStream.beginText();
			contentStream.newLineAtOffset(0, setting.getPageWidth()/2);
			PDFont font = new PDType1Font(FontName.COURIER);
			contentStream.setFont(font, 11);
			contentStream.setLeading(14.5f);
			contentStream.showText("Quotation");
			contentStream.newLine();
			contentStream.endText();
			
			addRow(contentStream, setting, 5, 10, 15);
			
			contentStream.close();
			document.save("C:\\Users\\SuriJ\\OneDrive - Calyx\\Documents\\1\\pdfbox.pdf");
			document.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void addRow(PDPageContentStream contentStream, GlobalSetting setting, int columns, float cellWidth, float cellHeight) throws Exception{
		float cellBorder = 2;
		cellWidth = (setting.pageWidth/columns)-(columns*cellBorder);
		for(int i=0;i<columns;i++) {
			contentStream.setNonStrokingColor(Color.LIGHT_GRAY);
			contentStream.addRect(setting.presentLeftXCordinate, setting.presentTopYCordinate - cellHeight, cellWidth, cellHeight);
			contentStream.fill();	
			setting.shiftXWithoutPadding(cellWidth+cellBorder);
		}		
	}
	
	
}