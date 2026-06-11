package com.bms.service.export;

import java.awt.Color;
import java.text.SimpleDateFormat;

import com.bms.bmsapi.dto.ExportDO;
import com.bms.bmsapi.repository.model.Quotation;
import com.bms.service.NoDataFoundException;
import com.lowagie.text.pdf.PdfName;

public interface ExportService {

	public static SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
	public static PdfName quotationEntity = new PdfName("quotationEntity");
//	public static String fontLocation = "/fonts/poppins/Poppins-Regular.ttf";
	public static String fontLocation = "/fonts/calibri.ttff";
	public static String fontName = "Calibri";	
	public ExportDO export(Quotation quotation) throws NoDataFoundException, Exception;
	Color tableHeadingColor = new Color(32,68,92);
	Color headerColor = new Color(64,100,132);
}
