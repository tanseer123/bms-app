package com.bms.service.export;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.URL;
import java.util.Optional;

import javax.imageio.ImageIO;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFPalette;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.hssf.util.HSSFColor.HSSFColorPredefined;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.ClientAnchor.AnchorType;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Picture;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.bms.bmsapi.dto.ExportDO;
import com.bms.bmsapi.repository.model.MotorDetails;
import com.bms.bmsapi.repository.model.Quotation;
import com.bms.bmsapi.repository.model.QuotationParticularItems;
import com.bms.bmsapi.repository.model.QuotationScopeOfWork;
import com.bms.bmsapi.repository.model.QuotationTermsAndConditions;
import com.bms.service.Entity;
import com.bms.service.NoDataFoundException;
import com.bms.service.TypeOfOffer;

import lombok.Getter;
import lombok.Setter;

@Service
@Qualifier("excel_reports")
public class ExcelExportServiceImpl implements ExportService {

	@Value("${static.website.url}")
	private String staticWebSiteURL;
	private float rowHeight = 15f;

	@Getter
	@Setter
	private class PageDetails {
		int presentRow = 1;
		int startColumn = 0;
		int endColumn = 8;

		public int nextRow() {
			return ++presentRow;
		}

		public int middleColumn() {
			return (endColumn - startColumn) / 2;
		}
	}

	@Override
	public ExportDO export(Quotation quotation) throws NoDataFoundException, Exception {

		HSSFWorkbook workbook = new HSSFWorkbook();
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		HSSFSheet sheet = workbook.createSheet("Quotation");

		float WIDTH_UNIT_TO_INCHES_MULTIPLYER = (float) 0.0003;
		float A4_WIDTH_IN_INCHES = (float) 8.27;
		float A4_HEIGHT_IN_INCHES = (float) 11.69;

		float columnWidthInInches = A4_WIDTH_IN_INCHES / 7;
		for (int i = 0; i < 8; i++) {
			sheet.setColumnWidth(i, Long.valueOf(Math.round(columnWidthInInches/WIDTH_UNIT_TO_INCHES_MULTIPLYER)).intValue());
		}

		
		HSSFPalette palette = workbook.getCustomPalette();
		palette.setColorAtIndex(HSSFColor.HSSFColorPredefined.ROYAL_BLUE.getIndex(),
		        (byte) 32,  //RGB red (0-255)
		        (byte) 68,    //RGB green
		        (byte) 92     //RGB blue
		);
		
		palette.setColorAtIndex(HSSFColor.HSSFColorPredefined.BLUE_GREY.getIndex(),
		        (byte) 64,  //RGB red (0-255)
		        (byte) 100,    //RGB green
		        (byte) 132     //RGB blue
		);
		
		PageDetails page = new PageDetails();

		addHeader(page, workbook, sheet, quotation);
		page.nextRow();
		addClientDetails(page, workbook, sheet, quotation);
		page.nextRow();
		addMotorDetails(page, workbook, sheet, quotation);
		page.nextRow();
		addParticularsDetails(page, workbook, sheet, quotation);
		page.nextRow();
		addScope(page, workbook, sheet, quotation);
		page.nextRow();
		addTermsAndConditions(page, workbook, sheet, quotation);
		page.nextRow();
		addFooter(page, workbook, sheet, quotation);

		workbook.write(out);
		ExportDO exportDO = new ExportDO(out, quotation.getRefNumber() + ".xls");
		return exportDO;
	}

	public static int poiWidthToPixels(final double widthUnits) {
		if (widthUnits <= 256) {
			return (int) Math.round((widthUnits / 28));
		} else {
			return (int) (Math.round(widthUnits * 9 / 256));
		}
	}

	private void addFooter(PageDetails page, HSSFWorkbook workbook, HSSFSheet sheet, Quotation quotation)
			throws Exception {

		page.nextRow();
		HSSFRow forVikasRow = sheet.createRow(page.nextRow());
		forVikasRow.setHeightInPoints(15f);

		sheet.addMergedRegion(new CellRangeAddress(page.getPresentRow(), page.getPresentRow(), page.getEndColumn() - 3,
				page.getEndColumn() - 2));
		HSSFCell forVikasCell = forVikasRow.createCell(page.getEndColumn() - 3);
		
		HSSFFont forVikasFont = forVikasCell.getSheet().getWorkbook().createFont();
		forVikasFont.setFontName(ExportService.fontName);
		HSSFCellStyle forVikasCellStyle = forVikasCell.getSheet().getWorkbook().createCellStyle();
		forVikasCellStyle.setAlignment(HorizontalAlignment.CENTER);
		
		forVikasCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		forVikasCellStyle.setFont(forVikasFont);
		forVikasCellStyle.setWrapText(true);
		forVikasCellStyle.setFont(forVikasFont);
		forVikasCell.setCellStyle(forVikasCellStyle);
		Entity entity = Entity.getEntity(quotation.getClientEntity());
		forVikasCell.setCellValue("For " + entity.getFullName());

		final CreationHelper helper = workbook.getCreationHelper();
		final Drawing drawing = sheet.createDrawingPatriarch();
		final int pictureIndex = workbook.addPicture(getPicture(staticWebSiteURL + "/images/authorized_signatory.png"),
				Workbook.PICTURE_TYPE_PNG);

		page.nextRow();
		final ClientAnchor anchor = helper.createClientAnchor();
		anchor.setAnchorType(AnchorType.MOVE_AND_RESIZE);
		
		anchor.setCol1(page.getEndColumn() - 3);
		anchor.setRow1(page.getPresentRow());
		anchor.setRow2(page.getPresentRow() + 4);
		anchor.setCol2(page.getEndColumn() - 1);
		
		anchor.setDx1(anchor.getDx1()+400);
		anchor.setDy1(anchor.getDy1()+300);
		
		final Picture pict = drawing.createPicture(anchor, pictureIndex);
		pict.resize(0.7, 0.7);

		page.setPresentRow(page.getPresentRow() + 3);
		HSSFRow scopeHeaderRow = sheet.createRow(page.nextRow());
		scopeHeaderRow.setHeightInPoints(15f);

		sheet.addMergedRegion(new CellRangeAddress(page.getPresentRow(), page.getPresentRow(), page.getEndColumn() - 3,
				page.getEndColumn() - 2));
		HSSFCell motorDetailsHeaderCell = scopeHeaderRow.createCell(page.getEndColumn() - 3);

		HSSFFont motorDetailsHeaderFont = motorDetailsHeaderCell.getSheet().getWorkbook().createFont();
		motorDetailsHeaderFont.setFontName(ExportService.fontName);
		HSSFCellStyle motorDetailsHeaderCellStyle = motorDetailsHeaderCell.getSheet().getWorkbook().createCellStyle();
		motorDetailsHeaderCellStyle.setAlignment(HorizontalAlignment.CENTER);
		motorDetailsHeaderCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		motorDetailsHeaderCellStyle.setFont(motorDetailsHeaderFont);
		motorDetailsHeaderCellStyle.setWrapText(true);
		motorDetailsHeaderCellStyle.setFont(motorDetailsHeaderFont);
		motorDetailsHeaderCell.setCellStyle(motorDetailsHeaderCellStyle);
		motorDetailsHeaderCell.setCellValue("(Authorized Signatory)");

		final int footerIndex = workbook.addPicture(
				getPicture(staticWebSiteURL + "/images/" + quotation.getClientEntity() + "_footer.png"),
				Workbook.PICTURE_TYPE_PNG);

		page.nextRow();
		final ClientAnchor footerAnchor = helper.createClientAnchor();
		footerAnchor.setAnchorType(AnchorType.MOVE_AND_RESIZE);
		footerAnchor.setCol1(page.getStartColumn());
		footerAnchor.setRow1(page.getPresentRow());
		footerAnchor.setRow2(page.getPresentRow() + 4);
		footerAnchor.setCol2(page.getEndColumn());
		final Picture pfooterPict = drawing.createPicture(footerAnchor, footerIndex);
		pfooterPict.resize(1, 1);
	}

	private void addTermsAndConditions(PageDetails page, HSSFWorkbook workbook, HSSFSheet sheet, Quotation quotation)
			throws Exception {
		page.nextRow();
		HSSFRow scopeHeaderRow = sheet.createRow(page.nextRow());
		scopeHeaderRow.setHeightInPoints(15f);

		sheet.addMergedRegion(new CellRangeAddress(page.getPresentRow(), page.getPresentRow(), page.getStartColumn(),
				page.getEndColumn()-1));
		HSSFCell motorDetailsHeaderCell = scopeHeaderRow.createCell(page.getStartColumn());

		HSSFFont motorDetailsHeaderFont = motorDetailsHeaderCell.getSheet().getWorkbook().createFont();
		motorDetailsHeaderFont.setFontName(ExportService.fontName);
		motorDetailsHeaderFont.setBold(true);
		motorDetailsHeaderFont.setUnderline(Font.U_SINGLE);
		HSSFCellStyle motorDetailsHeaderCellStyle = motorDetailsHeaderCell.getSheet().getWorkbook().createCellStyle();
		motorDetailsHeaderCellStyle.setAlignment(HorizontalAlignment.LEFT);
		motorDetailsHeaderCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		motorDetailsHeaderCellStyle.setFont(motorDetailsHeaderFont);
		motorDetailsHeaderCellStyle.setWrapText(true);
		motorDetailsHeaderCellStyle.setFont(motorDetailsHeaderFont);
		motorDetailsHeaderCell.setCellStyle(motorDetailsHeaderCellStyle);
		motorDetailsHeaderCell.setCellValue("TERMS AND CONDITIONS");

		for (QuotationTermsAndConditions tnc : quotation.getQuotationTermsAndConditions()) {
			if (tnc.getTermsAndConditions() != null) {
				for (String sowData : tnc.getTermsAndConditions().split("\n")) {
					HSSFRow scopeDataRow = sheet.createRow(page.nextRow());
					if(sowData.length()>152) {
						int numberOflines = sowData.length()/152;
						scopeDataRow.setHeightInPoints((numberOflines+1)*15f);	
					}else {
						scopeDataRow.setHeightInPoints(15f);	
					}

					sheet.addMergedRegion(new CellRangeAddress(page.getPresentRow(), page.getPresentRow(),
							page.getStartColumn(), page.getEndColumn()));

					HSSFFont motorDetailsHeaderDataFont = workbook.createFont();
					motorDetailsHeaderDataFont.setFontName(ExportService.fontName);
					HSSFCellStyle motorDetailsHeaderDataCellStyle = workbook.createCellStyle();
					motorDetailsHeaderDataCellStyle.setAlignment(HorizontalAlignment.LEFT);
					motorDetailsHeaderDataCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
					motorDetailsHeaderDataCellStyle.setFont(motorDetailsHeaderDataFont);
					motorDetailsHeaderDataCellStyle.setWrapText(true);
					motorDetailsHeaderDataCellStyle.setFont(motorDetailsHeaderDataFont);

					HSSFCell serialNumberCell = scopeDataRow.createCell(page.getStartColumn());
					serialNumberCell.setCellStyle(motorDetailsHeaderDataCellStyle);
					serialNumberCell.setCellValue(sowData);
				}
			}
		}
	}

	private void addScope(PageDetails page, HSSFWorkbook workbook, HSSFSheet sheet, Quotation quotation)
			throws Exception {
		page.nextRow();
		HSSFRow thankyouRow = sheet.createRow(page.nextRow());
		thankyouRow.setHeightInPoints(15f);

		sheet.addMergedRegion(new CellRangeAddress(page.getPresentRow(), page.getPresentRow(), page.getStartColumn(),
				page.getEndColumn()-1));
		
		HSSFFont thankYouFont = workbook.createFont();
		thankYouFont.setFontName(ExportService.fontName);		
		
		HSSFCellStyle thankYouCellStyle = workbook.createCellStyle();
		thankYouCellStyle.setAlignment(HorizontalAlignment.LEFT);
		thankYouCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		thankYouCellStyle.setFont(thankYouFont);
		thankYouCellStyle.setWrapText(true);
		thankYouCellStyle.setFont(thankYouFont);
		
		HSSFCell thankYouCell = thankyouRow.createCell(page.getStartColumn());
		thankYouCell.setCellStyle(thankYouCellStyle);
		thankYouCell.setCellValue("We kindly request you to give us an opportunity to serve your organization.");
		
		HSSFFont motorDetailsHeaderFont = workbook.createFont();
		motorDetailsHeaderFont.setFontName(ExportService.fontName);
		motorDetailsHeaderFont.setBold(true);
		motorDetailsHeaderFont.setUnderline(Font.U_SINGLE);
		
		HSSFCellStyle motorDetailsHeaderCellStyle = workbook.createCellStyle();
		motorDetailsHeaderCellStyle.setAlignment(HorizontalAlignment.LEFT);
		motorDetailsHeaderCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		motorDetailsHeaderCellStyle.setFont(motorDetailsHeaderFont);
		motorDetailsHeaderCellStyle.setWrapText(true);
		motorDetailsHeaderCellStyle.setFont(motorDetailsHeaderFont);
		
		page.nextRow();
		
		HSSFRow scopeHeaderRow = sheet.createRow(page.nextRow());
		scopeHeaderRow.setHeightInPoints(15f);
		sheet.addMergedRegion(new CellRangeAddress(page.getPresentRow(), page.getPresentRow(), page.getStartColumn(),
				page.getEndColumn()-1));

		for (QuotationScopeOfWork sow : quotation.getQuotationScopeOfWork()) {
			
			HSSFCell motorDetailsHeaderCell = scopeHeaderRow.createCell(page.getStartColumn());
			motorDetailsHeaderCell.setCellStyle(motorDetailsHeaderCellStyle);
			motorDetailsHeaderCell.setCellValue(sow.getScopeOfWorkName());
			
			if (sow.getScopeOfWork() != null) {
				for (String sowData : sow.getScopeOfWork().split("\n")) {
					HSSFRow scopeDataRow = sheet.createRow(page.nextRow());
					if(sowData.length()>152) {
						int numberOflines = sowData.length()/152;
						scopeDataRow.setHeightInPoints((numberOflines+1)*15f);	
					}else {
						scopeDataRow.setHeightInPoints(15f);	
					}

					sheet.addMergedRegion(new CellRangeAddress(page.getPresentRow(), page.getPresentRow(),
							page.getStartColumn(), page.getEndColumn()));

					HSSFFont motorDetailsHeaderDataFont = workbook.createFont();
					motorDetailsHeaderDataFont.setFontName(ExportService.fontName);
					HSSFCellStyle motorDetailsHeaderDataCellStyle = workbook.createCellStyle();
					motorDetailsHeaderDataCellStyle.setAlignment(HorizontalAlignment.LEFT);
					motorDetailsHeaderDataCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
					motorDetailsHeaderDataCellStyle.setFont(motorDetailsHeaderDataFont);
					motorDetailsHeaderDataCellStyle.setWrapText(true);
					motorDetailsHeaderDataCellStyle.setFont(motorDetailsHeaderDataFont);

					HSSFCell serialNumberCell = scopeDataRow.createCell(page.getStartColumn());
					serialNumberCell.setCellStyle(motorDetailsHeaderDataCellStyle);
					serialNumberCell.setCellValue(sowData);
				}
			}
		}
	}

	private void addParticularsDetails(PageDetails page, HSSFWorkbook workbook, HSSFSheet sheet, Quotation quotation)
			throws Exception {

		page.nextRow();
		HSSFRow motorDetailsHeaderRow = sheet.createRow(page.nextRow());
		motorDetailsHeaderRow.setHeightInPoints(15f);
//		sheet.addMergedRegion(new CellRangeAddress(page.getPresentRow(), page.getPresentRow(), page.getStartColumn(),
//				page.getStartColumn() + 1));
		HSSFCell motorDetailsHeaderCell = motorDetailsHeaderRow.createCell(page.getStartColumn());

		HSSFFont motorDetailsHeaderFont = motorDetailsHeaderCell.getSheet().getWorkbook().createFont();
		motorDetailsHeaderFont.setFontName(ExportService.fontName);
		HSSFCellStyle motorDetailsHeaderCellStyle = motorDetailsHeaderCell.getSheet().getWorkbook().createCellStyle();
		motorDetailsHeaderCellStyle.setAlignment(HorizontalAlignment.LEFT);
		motorDetailsHeaderCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		motorDetailsHeaderCellStyle.setFont(motorDetailsHeaderFont);
		motorDetailsHeaderCellStyle.setWrapText(true);
		motorDetailsHeaderCellStyle.setFont(motorDetailsHeaderFont);
		motorDetailsHeaderCell.setCellStyle(motorDetailsHeaderCellStyle);
		motorDetailsHeaderCell.setCellValue("PARTICULARS");

		motorDetailsHeaderFont.setColor(HSSFColor.HSSFColorPredefined.WHITE.getIndex());
		motorDetailsHeaderCellStyle.setFillForegroundColor(HSSFColor.toHSSFColor(HSSFColorPredefined.ROYAL_BLUE.getColor()));
		motorDetailsHeaderCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		
		HSSFRow particularHeaderRow = sheet.createRow(page.nextRow());
		particularHeaderRow.setHeightInPoints(15f);

		HSSFFont motorDetailsHeaderDataFont = workbook.createFont();
		motorDetailsHeaderDataFont.setFontName(ExportService.fontName);
		HSSFCellStyle motorDetailsHeaderDataCellStyle = workbook.createCellStyle();
		motorDetailsHeaderDataCellStyle.setAlignment(HorizontalAlignment.LEFT);
		motorDetailsHeaderDataCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		motorDetailsHeaderDataCellStyle.setFont(motorDetailsHeaderDataFont);
		motorDetailsHeaderDataCellStyle.setWrapText(true);
		motorDetailsHeaderDataCellStyle.setFont(motorDetailsHeaderDataFont);

		motorDetailsHeaderDataFont.setColor(HSSFColor.HSSFColorPredefined.WHITE.getIndex());
		motorDetailsHeaderDataCellStyle.setFillForegroundColor(HSSFColor.toHSSFColor(HSSFColorPredefined.BLUE_GREY.getColor()));
		motorDetailsHeaderDataCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		
		HSSFCell serialNumberCell = particularHeaderRow.createCell(page.getStartColumn());
		serialNumberCell.setCellStyle(motorDetailsHeaderDataCellStyle);
		serialNumberCell.setCellValue("Sl No");

		HSSFCell ratingCell = particularHeaderRow.createCell(page.getStartColumn() + 1);
		ratingCell.setCellStyle(motorDetailsHeaderDataCellStyle);
		ratingCell.setCellValue("PARTICULARS");

		sheet.addMergedRegion(new CellRangeAddress(page.getPresentRow(), page.getPresentRow(),
				page.getStartColumn() + 1, page.getStartColumn() + 2));

		HSSFCell rpmCell = particularHeaderRow.createCell(page.getStartColumn() + 3);
		rpmCell.setCellStyle(motorDetailsHeaderDataCellStyle);
		rpmCell.setCellValue("UNIT");

		HSSFCell frameCell = particularHeaderRow.createCell(page.getStartColumn() + 4);
		frameCell.setCellStyle(motorDetailsHeaderDataCellStyle);
		frameCell.setCellValue("QTY");

		HSSFCell machineNumberCell = particularHeaderRow.createCell(page.getStartColumn() + 5);
		machineNumberCell.setCellStyle(motorDetailsHeaderDataCellStyle);
		machineNumberCell.setCellValue("RATE");

		HSSFCell hsnCodeCell = particularHeaderRow.createCell(page.getStartColumn() + 6);
		hsnCodeCell.setCellStyle(motorDetailsHeaderDataCellStyle);
		hsnCodeCell.setCellValue("AMOUNT");

		HSSFFont motorDetailsDataFont = workbook.createFont();
		motorDetailsDataFont.setFontName(ExportService.fontName);
		HSSFCellStyle motorDetailsDataCellStyle = workbook.createCellStyle();
		motorDetailsDataCellStyle.setAlignment(HorizontalAlignment.LEFT);
		motorDetailsDataCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		motorDetailsDataCellStyle.setFont(motorDetailsDataFont);
		motorDetailsDataCellStyle.setWrapText(true);
		motorDetailsDataCellStyle.setFont(motorDetailsDataFont);

		
		
		for (QuotationParticularItems particular : quotation.getQuotationParticulars().getQuotationParticularItems()) {

			HSSFRow motorDetailsDataRow = sheet.createRow(page.nextRow());
			motorDetailsDataRow.setHeightInPoints(15f);

			HSSFCell serialNumberDataCell = motorDetailsDataRow.createCell(page.getStartColumn());
			serialNumberDataCell.setCellStyle(motorDetailsDataCellStyle);
			serialNumberDataCell.setCellValue(Optional.ofNullable(particular.getSerialNumber()).orElse(""));

			HSSFCell particularsDataCell = motorDetailsDataRow.createCell(page.getStartColumn() + 1);
			particularsDataCell.setCellStyle(motorDetailsDataCellStyle);
			particularsDataCell.setCellValue(Optional.ofNullable(particular.getParticulars()).orElse(""));

			sheet.addMergedRegion(new CellRangeAddress(page.getPresentRow(), page.getPresentRow(),
					page.getStartColumn() + 1, page.getStartColumn() + 2));

			HSSFCell unitDataCell = motorDetailsDataRow.createCell(page.getStartColumn() + 3);
			unitDataCell.setCellStyle(motorDetailsDataCellStyle);
			unitDataCell.setCellValue(Optional.ofNullable(particular.getUom()).orElse(""));

			HSSFCell quantityDataCell = motorDetailsDataRow.createCell(page.getStartColumn() + 4);
			quantityDataCell.setCellStyle(motorDetailsDataCellStyle);
			quantityDataCell.setCellValue(particular.getQuantity());

			HSSFCell rateDataCell = motorDetailsDataRow.createCell(page.getStartColumn() + 5);
			rateDataCell.setCellStyle(motorDetailsDataCellStyle);
			rateDataCell.setCellValue(Optional.ofNullable(particular.getRate()).orElse(0d));

			HSSFCell amountDataCell = motorDetailsDataRow.createCell(page.getStartColumn() + 6);
			amountDataCell.setCellStyle(motorDetailsDataCellStyle);
			amountDataCell.setCellValue(Optional.ofNullable(particular.getAmount()).orElse(0d));
		}
		
		HSSFRow totalRow = sheet.createRow(page.nextRow());
		HSSFCell totalHeaderCell = totalRow.createCell(page.getStartColumn());
		
		totalHeaderCell.setCellValue("TOTAL");

		sheet.addMergedRegion(new CellRangeAddress(page.getPresentRow(), page.getPresentRow(),
				page.getStartColumn(), page.getStartColumn() + 5));
		
		HSSFFont totalHeaderFont = workbook.createFont();
		totalHeaderFont.setFontName(ExportService.fontName);
		HSSFCellStyle totalHeaderCellStyle = workbook.createCellStyle();
		totalHeaderCellStyle.setAlignment(HorizontalAlignment.RIGHT);
		totalHeaderCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		totalHeaderCellStyle.setFont(totalHeaderFont);
		totalHeaderCellStyle.setWrapText(true);
		totalHeaderCell.setCellStyle(totalHeaderCellStyle);
		
		totalHeaderCellStyle.setFillForegroundColor(HSSFColor.toHSSFColor(HSSFColorPredefined.GREY_25_PERCENT.getColor()));
		totalHeaderCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		
		String total = String.format("%.2f", getTotalAmout(quotation));
		HSSFCell totalCell = totalRow.createCell(page.getEndColumn()-1);
		
		totalCell.setCellValue(total);

		HSSFFont totalFont = workbook.createFont();
		totalFont.setFontName(ExportService.fontName);
		HSSFCellStyle totalCellStyle = workbook.createCellStyle();
		totalCellStyle.setAlignment(HorizontalAlignment.LEFT);
		totalCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		totalCellStyle.setFont(totalFont);
		totalCellStyle.setWrapText(true);
		totalCell.setCellStyle(totalCellStyle);
		totalCellStyle.setFillForegroundColor(HSSFColor.toHSSFColor(HSSFColorPredefined.GREY_25_PERCENT.getColor()));
		totalCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
	}

	private void addMotorDetails(PageDetails page, HSSFWorkbook workbook, HSSFSheet sheet, Quotation quotation)
			throws Exception {

		page.nextRow();
		HSSFRow motorDetailsHeaderRow = sheet.createRow(page.nextRow());
		motorDetailsHeaderRow.setHeightInPoints(15f);
//		sheet.addMergedRegion(new CellRangeAddress(page.getPresentRow(), page.getPresentRow(), page.getStartColumn(),
//				page.getStartColumn() + 1));
		HSSFCell motorDetailsHeaderCell = motorDetailsHeaderRow.createCell(page.getStartColumn());
		
		HSSFFont motorDetailsHeaderFont = motorDetailsHeaderCell.getSheet().getWorkbook().createFont();
		motorDetailsHeaderFont.setFontName(ExportService.fontName);
		
		HSSFCellStyle motorDetailsHeaderCellStyle = motorDetailsHeaderCell.getSheet().getWorkbook().createCellStyle();
		
		motorDetailsHeaderFont.setColor(HSSFColor.HSSFColorPredefined.WHITE.getIndex());
		motorDetailsHeaderCellStyle.setFillForegroundColor(HSSFColor.toHSSFColor(HSSFColorPredefined.ROYAL_BLUE.getColor()));
		motorDetailsHeaderCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		
		motorDetailsHeaderCellStyle.setAlignment(HorizontalAlignment.LEFT);
		motorDetailsHeaderCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		motorDetailsHeaderCellStyle.setFont(motorDetailsHeaderFont);
		motorDetailsHeaderCellStyle.setWrapText(true);
		motorDetailsHeaderCellStyle.setFont(motorDetailsHeaderFont);
		motorDetailsHeaderCell.setCellStyle(motorDetailsHeaderCellStyle);
		motorDetailsHeaderCell.setCellValue("MOTOR DETAILS");

		HSSFRow motorDetailsHeaderDataRow = sheet.createRow(page.nextRow());
		motorDetailsHeaderDataRow.setHeightInPoints(15f);

		HSSFFont motorDetailsHeaderDataFont = workbook.createFont();
		motorDetailsHeaderDataFont.setFontName(ExportService.fontName);
		HSSFCellStyle motorDetailsHeaderDataCellStyle = workbook.createCellStyle();
		motorDetailsHeaderDataCellStyle.setAlignment(HorizontalAlignment.LEFT);
		motorDetailsHeaderDataCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		motorDetailsHeaderDataCellStyle.setFont(motorDetailsHeaderDataFont);
		motorDetailsHeaderDataCellStyle.setWrapText(true);

		motorDetailsHeaderDataFont.setColor(HSSFColor.HSSFColorPredefined.WHITE.getIndex());
		motorDetailsHeaderDataCellStyle.setFillForegroundColor(HSSFColor.toHSSFColor(HSSFColorPredefined.BLUE_GREY.getColor()));
		motorDetailsHeaderDataCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		
		HSSFCell serialNumberCell = motorDetailsHeaderDataRow.createCell(page.getStartColumn());
		serialNumberCell.setCellStyle(motorDetailsHeaderDataCellStyle);
		serialNumberCell.setCellValue("Sl No");

		HSSFCell makeCell = motorDetailsHeaderDataRow.createCell(page.getStartColumn() + 1);
		makeCell.setCellStyle(motorDetailsHeaderDataCellStyle);
		makeCell.setCellValue("MAKE");
		
		HSSFCell ratingCell = motorDetailsHeaderDataRow.createCell(page.getStartColumn() + 2);
		ratingCell.setCellStyle(motorDetailsHeaderDataCellStyle);
		ratingCell.setCellValue("RATING");

		HSSFCell rpmCell = motorDetailsHeaderDataRow.createCell(page.getStartColumn() + 3);
		rpmCell.setCellStyle(motorDetailsHeaderDataCellStyle);
		rpmCell.setCellValue("RPM");

		HSSFCell frameCell = motorDetailsHeaderDataRow.createCell(page.getStartColumn() + 4);
		frameCell.setCellStyle(motorDetailsHeaderDataCellStyle);
		frameCell.setCellValue("FRAME");

		HSSFCell machineNumberCell = motorDetailsHeaderDataRow.createCell(page.getStartColumn() + 5);
		machineNumberCell.setCellStyle(motorDetailsHeaderDataCellStyle);
		machineNumberCell.setCellValue("MACHINE NO");

		HSSFCell additionalDetailsCell = motorDetailsHeaderDataRow.createCell(page.getStartColumn() + 6);
		additionalDetailsCell.setCellStyle(motorDetailsHeaderDataCellStyle);
		additionalDetailsCell.setCellValue("ADDITIONAL DETAILS");

//		HSSFCell hsnCodeCell = motorDetailsHeaderDataRow.createCell(page.getStartColumn() + 5);
//		hsnCodeCell.setCellStyle(motorDetailsHeaderDataCellStyle);
//		hsnCodeCell.setCellValue("HSN Code");



		HSSFFont motorDetailsDataFont = workbook.createFont();
		motorDetailsDataFont.setFontName(ExportService.fontName);
		HSSFCellStyle motorDetailsDataCellStyle = workbook.createCellStyle();
		motorDetailsDataCellStyle.setAlignment(HorizontalAlignment.LEFT);
		motorDetailsDataCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		motorDetailsDataCellStyle.setFont(motorDetailsDataFont);
		motorDetailsDataCellStyle.setWrapText(true);
		motorDetailsDataCellStyle.setFont(motorDetailsDataFont);

		for (MotorDetails motorDetail : quotation.getMotorDetails()) {

			HSSFRow motorDetailsDataRow = sheet.createRow(page.nextRow());
			motorDetailsDataRow.setHeightInPoints(15f);

			HSSFCell serialNumberDataCell = motorDetailsDataRow.createCell(page.getStartColumn());
			serialNumberDataCell.setCellStyle(motorDetailsDataCellStyle);
			serialNumberDataCell.setCellValue(motorDetail.getSlno());

			HSSFCell makeDataCell = motorDetailsDataRow.createCell(page.getStartColumn() + 1);
			makeDataCell.setCellStyle(motorDetailsDataCellStyle);
			makeDataCell.setCellValue(motorDetail.getMake());
			
			HSSFCell ratingDataCell = motorDetailsDataRow.createCell(page.getStartColumn() + 2);
			ratingDataCell.setCellStyle(motorDetailsDataCellStyle);
			ratingDataCell.setCellValue(motorDetail.getRating());

			HSSFCell rpmDataCell = motorDetailsDataRow.createCell(page.getStartColumn() + 3);
			rpmDataCell.setCellStyle(motorDetailsDataCellStyle);
			rpmDataCell.setCellValue(motorDetail.getRpm());

			HSSFCell frameDataCell = motorDetailsDataRow.createCell(page.getStartColumn() + 4);
			frameDataCell.setCellStyle(motorDetailsDataCellStyle);
			frameDataCell.setCellValue(motorDetail.getFrame());

			HSSFCell machineNumberDataCell = motorDetailsDataRow.createCell(page.getStartColumn() + 5);
			machineNumberDataCell.setCellStyle(motorDetailsDataCellStyle);
			machineNumberDataCell.setCellValue(motorDetail.getMachineNumber());

			HSSFCell additionalDetailsDataCell = motorDetailsDataRow.createCell(page.getStartColumn() + 6);
			additionalDetailsDataCell.setCellStyle(motorDetailsDataCellStyle);
			additionalDetailsDataCell.setCellValue(Optional.ofNullable(motorDetail.getAdditionalDetails()).orElse(""));


//			HSSFCell hsnCodeDataCell = motorDetailsDataRow.createCell(page.getStartColumn() + 5);
//			hsnCodeDataCell.setCellStyle(motorDetailsDataCellStyle);
//			hsnCodeDataCell.setCellValue(motorDetail.getHsnCode());

			
		}
	}

	private void addClientDetails(PageDetails page, HSSFWorkbook workbook, HSSFSheet sheet, Quotation quotation)
			throws Exception {
				
		HSSFRow clientAddressRow = sheet.createRow(page.nextRow());
		clientAddressRow.setHeightInPoints(15f);
		sheet.addMergedRegion(new CellRangeAddress(page.getPresentRow(), page.getPresentRow() + 5,
				page.getStartColumn(), page.getStartColumn() + 2));
		page.setPresentRow(page.getPresentRow() + 5);
		HSSFCell clientAddressCell = clientAddressRow.createCell(page.getStartColumn());

		HSSFFont clientAddressFont = clientAddressCell.getSheet().getWorkbook().createFont();
		clientAddressFont.setFontHeight((short)230);
		clientAddressFont.setFontName(ExportService.fontName);
		HSSFCellStyle clientAddressCellStyle = clientAddressCell.getSheet().getWorkbook().createCellStyle();
		clientAddressCellStyle.setAlignment(HorizontalAlignment.LEFT);
		clientAddressCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		clientAddressCellStyle.setFont(clientAddressFont);
		clientAddressCellStyle.setWrapText(true);
		clientAddressCellStyle.setFont(clientAddressFont);
		clientAddressCell.setCellStyle(clientAddressCellStyle);

		String clientDetails = "To\n" + quotation.getClientDetails().getClientName() + "\n"
				+ quotation.getClientDetails().getAddress();
		if (quotation.getClientDetails().getAddressLine2() != null) {
			clientDetails = clientDetails + "\n" + quotation.getClientDetails().getAddressLine2();
		}
		if (quotation.getClientDetails().getAddressLine3() != null) {
			clientDetails = clientDetails + "\n" + quotation.getClientDetails().getAddressLine3();
		}
		clientAddressCell.setCellValue(clientDetails);

		page.nextRow();
		HSSFRow contactDetailsRow = sheet.createRow(page.nextRow());
		contactDetailsRow.setHeightInPoints(15f);
		sheet.addMergedRegion(new CellRangeAddress(page.getPresentRow(), page.getPresentRow() + 3,
				page.getStartColumn(), page.getStartColumn() + 2));
		page.setPresentRow(page.getPresentRow() + 3);
		HSSFCell contactDetailsCell = contactDetailsRow.createCell(page.getStartColumn());
		HSSFFont contactDetailsFont = contactDetailsCell.getSheet().getWorkbook().createFont();
		contactDetailsFont.setFontHeight((short)230);
		contactDetailsFont.setFontName(ExportService.fontName);
		HSSFCellStyle contactDetailsCellStyle = contactDetailsCell.getSheet().getWorkbook().createCellStyle();
		contactDetailsCellStyle.setAlignment(HorizontalAlignment.LEFT);
		contactDetailsCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		contactDetailsCellStyle.setFont(contactDetailsFont);
		contactDetailsCellStyle.setWrapText(true);
		contactDetailsCellStyle.setFont(contactDetailsFont);
		contactDetailsCell.setCellStyle(contactDetailsCellStyle);
//		contactDetailsRow.setHeightInPoints(15f);

		String contactDetails = "Kind Attn: " + quotation.getClientDetails().getContactName();
		if (quotation.getClientDetails().getPhone() != null) {
			contactDetails = contactDetails + "\nMobile: " + quotation.getClientDetails().getPhone();
		}
		if (quotation.getClientDetails().getEmail() != null) {
			contactDetails = contactDetails + "\nEmail: " + quotation.getClientDetails().getEmail();
		}
		contactDetailsCell.setCellValue(contactDetails);

		page.nextRow();
		HSSFRow subjectRow = sheet.createRow(page.nextRow());
		subjectRow.setHeightInPoints(15f);
		HSSFCell subjectCell = subjectRow.createCell(page.getStartColumn());
		HSSFFont subjectFont = subjectCell.getSheet().getWorkbook().createFont();
		subjectFont.setFontHeight((short)230);
		subjectFont.setBold(true);
		subjectFont.setFontName(ExportService.fontName);
		HSSFCellStyle subjectCellStyle = subjectCell.getSheet().getWorkbook().createCellStyle();
		subjectCellStyle.setAlignment(HorizontalAlignment.LEFT);
		subjectCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		subjectCellStyle.setFont(subjectFont);
		subjectCellStyle.setWrapText(true);
		
		subjectCellStyle.setFont(subjectFont);
		subjectCell.setCellStyle(subjectCellStyle);
		subjectCell.setCellValue("Sub:- " + quotation.getSubject());
		sheet.addMergedRegion(new CellRangeAddress(page.getPresentRow(), page.getPresentRow() + 2,
				page.getStartColumn(), page.getEndColumn()-1));
		page.nextRow();page.nextRow();
		
		HSSFRow dearSirRow = sheet.createRow(page.nextRow());
		dearSirRow.setHeightInPoints(15f);
		HSSFCell dearSirCell = dearSirRow.createCell(page.getStartColumn());
		HSSFFont dearSirFont = dearSirCell.getSheet().getWorkbook().createFont();
		dearSirFont.setFontHeight((short)230);
		dearSirFont.setFontName(ExportService.fontName);
		HSSFCellStyle dearSirCellStyle = dearSirCell.getSheet().getWorkbook().createCellStyle();
		dearSirCellStyle.setAlignment(HorizontalAlignment.LEFT);
		dearSirCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		dearSirCellStyle.setFont(dearSirFont);
		dearSirCellStyle.setWrapText(true);
		dearSirCellStyle.setFont(dearSirFont);
		dearSirCell.setCellStyle(dearSirCellStyle);
		dearSirCell.setCellValue(quotation.getContent());
		sheet.addMergedRegion(new CellRangeAddress(page.getPresentRow(), page.getPresentRow() + 2,
				page.getStartColumn(), page.getEndColumn()-1));
	}

	private void addHeader(PageDetails page, HSSFWorkbook workbook, HSSFSheet sheet, Quotation quotation)
			throws Exception {
		final CreationHelper helper = workbook.getCreationHelper();
		final Drawing drawing = sheet.createDrawingPatriarch();
		final int pictureIndex = workbook.addPicture(
				getPicture(staticWebSiteURL + "/images/" + quotation.getClientEntity() + "_header.png"),
				Workbook.PICTURE_TYPE_PNG);

		final ClientAnchor anchor = helper.createClientAnchor();
		anchor.setAnchorType(AnchorType.MOVE_AND_RESIZE);
		anchor.setCol1(page.getStartColumn());
		anchor.setRow1(page.getPresentRow());
		anchor.setRow2(page.getPresentRow() + 14);
		anchor.setCol2(page.getEndColumn());
		final Picture pict = drawing.createPicture(anchor, pictureIndex);
		pict.resize(1, 1);
		page.setPresentRow(page.getPresentRow() + 13);
		HSSFRow headerRow = sheet.createRow(page.nextRow());
		HSSFCell headerCell = headerRow.createCell(page.middleColumn());
		HSSFFont headerFont = headerCell.getSheet().getWorkbook().createFont();		
		headerFont.setFontName(ExportService.fontName);
		headerFont.setBold(true);
		headerFont.setUnderline(Font.U_SINGLE);
		HSSFCellStyle headerCellStyle = headerCell.getSheet().getWorkbook().createCellStyle();
		headerCellStyle.setAlignment(HorizontalAlignment.CENTER);
		headerCellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		headerCellStyle.setFont(headerFont);
		headerRow.setHeightInPoints(rowHeight);
		headerCell.setCellStyle(headerCellStyle);
		headerFont.setFontHeightInPoints((short) 15);
		headerCellStyle.setFont(headerFont);
		headerCell.setCellValue(TypeOfOffer.getTypeOfOffer(quotation.getTypeOfOffer()).getOfferName());
//		sheet.addMergedRegion(new CellRangeAddress(page.getPresentRow(), page.getPresentRow(), page.middleColumn()-1,
//				page.middleColumn()));

		HSSFRow headerRow2 = sheet.createRow(page.nextRow());
		HSSFCell headerCell2 = headerRow2.createCell(page.getStartColumn());
		HSSFFont headerFont2 = headerCell2.getSheet().getWorkbook().createFont();
		headerFont2.setFontName(ExportService.fontName);
		HSSFCellStyle cellStyle2 = headerCell2.getSheet().getWorkbook().createCellStyle();
		cellStyle2.setFont(headerFont2);
		headerCell2.setCellStyle(cellStyle2);
		headerCell2.setCellValue("Ref No: " + quotation.getRefNumber());

		sheet.addMergedRegion(new CellRangeAddress(page.getPresentRow(), page.getPresentRow(), page.getStartColumn(),
				page.getStartColumn() + 1));

		HSSFCell headerCell3 = headerRow2.createCell(page.getEndColumn() - 1);
		HSSFFont headerFont3 = headerCell3.getSheet().getWorkbook().createFont();
		headerFont3.setFontName(ExportService.fontName);
		HSSFCellStyle cellStyle3 = headerCell3.getSheet().getWorkbook().createCellStyle();
		cellStyle3.setFont(headerFont3);
		headerCell3.setCellStyle(cellStyle3);
		headerCell3.setCellValue("Date : " + format.format(quotation.getCreatedDate()));

//		sheet.addMergedRegion(new CellRangeAddress(page.getPresentRow(), page.getPresentRow(), page.getEndColumn() - 2,
//				page.getEndColumn() - 1));
	}
	
	private byte[] getPicture(String url) throws Exception {
		ByteArrayOutputStream imageStream = new ByteArrayOutputStream();
		URL imageUrl = new URL(url);
		BufferedImage image = ImageIO.read(imageUrl);
		ImageIO.write(image, "png", imageStream);

		return imageStream.toByteArray();
	}
	
	private double getTotalAmout(Quotation quotation) {
		return quotation.getQuotationParticulars().getQuotationParticularItems().stream().filter(item -> item.getAmount() != null)
				.mapToDouble(item -> item.getAmount()).sum();
	}

}
