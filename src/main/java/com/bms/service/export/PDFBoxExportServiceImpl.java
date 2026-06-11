package com.bms.service.export;

import java.io.File;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.bms.bmsapi.dto.ExportDO;
import com.bms.bmsapi.repository.model.Quotation;
import com.bms.service.NoDataFoundException;

@Service
@Qualifier("pdfbox_reports")
public class PDFBoxExportServiceImpl implements ExportService {

	PDFBoxElements elements = new PDFBoxElements();
	
	@Override
	public ExportDO export(Quotation quotation) throws NoDataFoundException, Exception {
		
		PDDocument document = new PDDocument();

		PDPage page = new PDPage();
		document.addPage(page);
		GlobalSetting setting = new GlobalSetting(page.getCropBox());

		PDPageContentStream contentStream = new PDPageContentStream(document, page);

		elements.addHeaderImage(contentStream, document, setting);
		elements.addHeadingAndDate(contentStream, setting);
		elements.addRow(contentStream, setting, 5, 10, 15);
		contentStream.close();

		document.save(new File("C:\\Jagadish\\work\\projects\\BMS\\doc\\pdfboxdoc.pdf"));

		document.close();

		return null;
	}

	public static void main(String[] args) {
		try {
			new PDFBoxExportServiceImpl().export(null);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
