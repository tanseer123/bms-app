package com.bms.service.export;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Image;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;

@Component
public class ITextLegacyHeaderFooterPageEvent extends PdfPageEventHelper {

	@Value("${static.website.url}")
	private String staticWebSiteURL;

	public void onStartPage(PdfWriter writer, Document document) {
		try {
			if (document.getPageNumber() > 1) {
				PdfPTable pageHeadingTable = new PdfPTable(1);
				pageHeadingTable.setWidthPercentage(100);
				PdfPCell heading = new PdfPCell();
				heading.setBorder(0);
				heading.setMinimumHeight(20f);
				pageHeadingTable.addCell(heading);
				document.add(pageHeadingTable);
			}
		} catch (DocumentException e) {
			e.printStackTrace();
		}
	}

	public void onEndPage(PdfWriter writer, Document document) {
		try {			
			String entity = writer.getInfo().getAsString(ExportService.quotationEntity).toString();		
			Image footer = Image.getInstance(staticWebSiteURL + "/images/"+entity+"_footer.png");
			//Image footer = Image.getInstance("src/main/resources/static/images/"+entity+"_footer.png");
			if(entity.equalsIgnoreCase("1")){
				footer.scalePercent(47, 47);
			}
			else {
				System.out.println("footer else executedf");
				footer.scalePercent(59, 59);
			}

			footer.setAlignment(Element.ALIGN_CENTER);
			footer.setAbsolutePosition(8, 2);
			//document.add(footer);
			writer.getDirectContent().addImage(footer, true);

		} catch (IOException | DocumentException e) {
			e.printStackTrace();
		}
	}
	
	public void onCloseDocument(PdfWriter writer,Document document) {
//		document.set
    }
}