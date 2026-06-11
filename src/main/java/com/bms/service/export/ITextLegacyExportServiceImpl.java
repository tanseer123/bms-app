package com.bms.service.export;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.bms.bmsapi.dto.ExportDO;
import com.bms.bmsapi.repository.model.MotorDetails;
import com.bms.bmsapi.repository.model.Quotation;
import com.bms.bmsapi.repository.model.QuotationParticularGroupText;
import com.bms.bmsapi.repository.model.QuotationParticularGroups;
import com.bms.bmsapi.repository.model.QuotationParticularItems;
import com.bms.bmsapi.repository.model.QuotationParticulars;
import com.bms.bmsapi.repository.model.QuotationScopeOfWork;
import com.bms.bmsapi.repository.model.QuotationTermsAndConditions;
import com.bms.service.Entity;
import com.bms.service.NoDataFoundException;
import com.bms.service.QuotationParticularsType;
import com.bms.service.TypeOfOffer;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.GrayColor;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;

@Service
@Qualifier("itext_legacy_reports")
public class ITextLegacyExportServiceImpl implements ExportService {

	@Value("${static.website.url}")
	private String staticWebSiteURL;

	@Autowired
	private ITextLegacyHeaderFooterPageEvent event;

	Color headerBackground = Color.LIGHT_GRAY;

	Font headerTextFont = FontFactory.getFont(fontLocation, 11, Font.BOLD,  new Color(255, 255, 255));
	Font rowsTextFont = FontFactory.getFont(fontLocation, 11, Font.NORMAL, Color.BLACK);

	GrayColor bgColorDark = new GrayColor(0.95f);
	GrayColor bgColorLight = new GrayColor(0.97f);
	GrayColor bgColorTotal = new GrayColor(0.90f);



	@Override
	public ExportDO export(Quotation quotation) throws NoDataFoundException, Exception {
		try {
			return exportToPDF(quotation);
		} catch (DocumentException | IOException e) {
			e.printStackTrace();
			throw e;
		}
	}

	public ExportDO exportToPDF(Quotation quotation) throws DocumentException, MalformedURLException, IOException {

		Document document = new Document(PageSize.A4, 15, 15, 10, 70);
		document.setMarginMirroring(false);
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		PdfWriter writer = PdfWriter.getInstance(document, out);

		writer.setPageEvent(event);

		Entity entity = Entity.getEntity(quotation.getClientEntity());
		writer.getInfo().put(ExportService.quotationEntity, new com.lowagie.text.pdf.PdfString(entity.getId()));

		document.open();

		addHeader(document, quotation, entity);

		addDate(document, quotation);

//		addRefNumber(document, quotation);

//		document.add(new Paragraph("\n"));

		addClientDetails(document, writer, quotation);

		document.add(new Paragraph("\n"));

		com.lowagie.text.pdf.draw.LineSeparator lineSeparator = new LineSeparator(1, 100, Color.BLACK, Element.ALIGN_CENTER, 1);
		document.add(lineSeparator);

//		document.add(new Paragraph("\n"));

		addSubject(document, quotation);

		document.add(new Paragraph("\n"));

		if(quotation.getMotorDetails()!=null && quotation.getMotorDetails().size()>0) {
			addMotorDetails(writer, document, quotation);
			document.add(new Paragraph("\n"));
		}

		if (writer.getVerticalPosition(true) * 100 / writer.getPageSize().getHeight() < 10) {
			document.newPage();
		}

		if(quotation.getQuotationParticulars()!=null) {
			addParticulars(writer, document, quotation);
			document.add(new Paragraph("\n"));
		}

//		if (writer.getVerticalPosition(true) * 100 / writer.getPageSize().getHeight() < 30) {
//			document.newPage();
//		}

		if(quotation.getQuotationScopeOfWork()!=null && quotation.getQuotationScopeOfWork().size()>0) {
			addScopeOfWork(document, quotation);
			document.add(new Paragraph("\n"));
		}

		if(quotation.getQuotationTermsAndConditions()!=null && quotation.getQuotationTermsAndConditions().size()>0) {
			addTermsAndConditions(writer, document, quotation);
		}

		addfooterSignatory(writer, document, quotation);
		document.close();

		ExportDO exportDO = new ExportDO(out, quotation.getQuotationName()+".pdf");

		return exportDO;
	}

	private void addfooterSignatory(PdfWriter writer, Document document, Quotation quotation)
			throws MalformedURLException, IOException, DocumentException {

		Image signatoryImage = Image.getInstance(staticWebSiteURL + "/images/authorized_signatory.png");// check here for confirmation
		//Image signatoryImage = Image.getInstance("src/main/resources/static/images/authorized_signatory.png");
		signatoryImage.scalePercent(50, 60);
		signatoryImage.setXYRatio(10);
		signatoryImage.setAlignment(Element.ALIGN_CENTER);

		//Image stampImage = Image.getInstance("src/main/resources/static/images/authorized_signatory_stamp.png");
		//stampImage.setWidthPercentage(100);
		//stampImage.setXYRatio(10);
		//stampImage.setAlignment(Element.ALIGN_CENTER);

		Paragraph from = new Paragraph();
		from.setLeading(0f, 13f);
		Font fromFont = FontFactory.getFont(fontLocation, 12, Font.BOLD, Color.BLACK);
		from.setFont(fromFont);
		Entity entity = Entity.getEntity(quotation.getClientEntity());
		from.add("For " + entity.getFullName() + " \n");
		from.setAlignment(Element.ALIGN_CENTER);

		Paragraph fromFooter = new Paragraph();
		fromFooter.setLeading(0f, 13f);
		Font fromFooterFont = FontFactory.getFont(fontLocation, 12, Font.BOLD, Color.BLACK);
		fromFooter.setFont(fromFooterFont);
//		fromFooter.add("G.Imthiyaz\n");
		fromFooter.add("(Authorized Signatory)\n");
		fromFooter.setAlignment(Element.ALIGN_CENTER);

		PdfPTable fromTable = new PdfPTable(2);
		fromTable.setWidths(new float[] { 6, 5 });
		PdfPCell emptyCell = new PdfPCell();
		emptyCell.setBorder(0);

		PdfPCell fromCell = new PdfPCell();
		fromCell.setBorder(0);
		fromCell.setPhrase(from);
		fromCell.setHorizontalAlignment(Element.ALIGN_CENTER);
		fromTable.addCell(emptyCell);
		fromTable.addCell(fromCell);

		PdfPTable imageTable = new PdfPTable(3);
		imageTable.setWidths(new float[] { 1.5f, 4, 1.5f });

		PdfPCell emptyCellForImage = new PdfPCell();
		emptyCellForImage.setBorder(0);
		emptyCellForImage.setFixedHeight(1);

		PdfPCell signatoryImageCell = new PdfPCell(signatoryImage, true);
		signatoryImageCell.setBorder(0);
		signatoryImageCell.setFixedHeight(10f);
		signatoryImageCell.setHorizontalAlignment(Element.ALIGN_CENTER);
		imageTable.addCell(emptyCellForImage);
		imageTable.addCell(signatoryImageCell);
		imageTable.addCell(emptyCellForImage);

		fromTable.addCell(emptyCell);
		PdfPCell imageCellForImageTable = new PdfPCell();
		imageCellForImageTable.addElement(imageTable);
		imageCellForImageTable.setBorder(0);
		fromTable.addCell(imageCellForImageTable);

		PdfPCell fromFooterCell = new PdfPCell();
		fromFooterCell.setBorder(0);
		fromFooterCell.setPhrase(fromFooter);
		fromFooterCell.setHorizontalAlignment(Element.ALIGN_CENTER);
		fromTable.addCell(emptyCell);
		fromTable.addCell(fromFooterCell);

//		PdfPCell stampImageCell = new PdfPCell(stampImage, true);
//		stampImageCell.setBorder(0);
//		stampImageCell.setFixedHeight(85f);
//		stampImageCell.setHorizontalAlignment(Element.ALIGN_CENTER);
//		fromTable.addCell(emptyCell);
//		fromTable.addCell(stampImageCell);

		PdfPTable emptyTable = new PdfPTable(2);
		emptyTable.setWidths(new float[] { 6, 5 });
		PdfPCell emptyCellForSignature = new PdfPCell();
		emptyCellForSignature.setBorder(0);
		emptyCellForSignature.setFixedHeight(50f);
		PdfPCell emptyCellForSignature2 = new PdfPCell();
		emptyCellForSignature2.setBorder(0);
		emptyCellForSignature2.setFixedHeight(50f);
		emptyTable.addCell(emptyCellForSignature);
		emptyTable.addCell(emptyCellForSignature2);
		document.add(emptyTable);

		fromTable.setTotalWidth(document.right(document.rightMargin()) - document.left(document.leftMargin()));
		fromTable.writeSelectedRows(0, -1, document.left(document.leftMargin()),
				fromTable.getTotalHeight() + document.bottom(document.bottomMargin()) - 60, writer.getDirectContent());

	}

	private void addTermsAndConditions(PdfWriter writer, Document document, Quotation quotation)
			throws MalformedURLException, IOException, DocumentException {


		Paragraph termsAndConditionsHeading = new Paragraph();
		Font termsAndConditionsHeadingFont = FontFactory.getFont(fontLocation, 12, Font.BOLD | Font.UNDERLINE);
		termsAndConditionsHeading.setFont(termsAndConditionsHeadingFont);
		termsAndConditionsHeading.add("TERMS AND CONDITIONS\n");
		termsAndConditionsHeading.setAlignment(Element.ALIGN_LEFT);
		document.add(termsAndConditionsHeading);

		for (QuotationTermsAndConditions terms : quotation.getQuotationTermsAndConditions()) {

			Paragraph termsAndConditions = new Paragraph();
			Font termsAndConditionsFont = FontFactory.getFont(fontLocation, 12, Color.BLACK);
			termsAndConditions.setFont(termsAndConditionsFont);
			termsAndConditions.add(terms.getTermsAndConditions().replaceAll("\t", "  "));
			termsAndConditions.add("\n");

			termsAndConditions.setAlignment(Element.ALIGN_LEFT);
			document.add(termsAndConditions);
		}

	}

	private void addScopeOfWork(Document document, Quotation quotation)
			throws MalformedURLException, IOException, DocumentException {


		Paragraph kindlyRequest = new Paragraph();
		Font kindlyRequestFont = FontFactory.getFont(fontLocation, 12);
		kindlyRequest.setFont(kindlyRequestFont);
		kindlyRequest.add("We kindly request you to give us an opportunity to serve your organization.\n\n");
		kindlyRequest.setAlignment(Element.ALIGN_LEFT);
		document.add(kindlyRequest);

		Font scopeOfWorkFontHeading = FontFactory.getFont(fontLocation, 12, Font.BOLD | Font.UNDERLINE);

		Font scopeOfWorkFont = FontFactory.getFont(fontLocation, 12, Color.BLACK);

		for (QuotationScopeOfWork scopeofwork : quotation.getQuotationScopeOfWork()) {

			Paragraph scopeOfWorkHeading = new Paragraph();
			scopeOfWorkHeading.setFont(scopeOfWorkFontHeading);
			scopeOfWorkHeading.add(scopeofwork.getScopeOfWorkName() + "\n");
			scopeOfWorkHeading.setAlignment(Element.ALIGN_LEFT);
			document.add(scopeOfWorkHeading);

			Paragraph scopeOfWork = new Paragraph();
			scopeOfWork.setFont(scopeOfWorkFont);
			scopeOfWork.add(scopeofwork.getScopeOfWork() + "\n");
			scopeOfWork.setAlignment(Element.ALIGN_LEFT);
			document.add(scopeOfWork);

		}
	}

	private double getTotalAmout(Quotation quotation) {
		return quotation.getQuotationParticulars().getQuotationParticularItems().stream().filter(item -> item.getAmount() != null)
				.mapToDouble(item -> item.getAmount()).sum();
	}

	private void addSubject(Document document, Quotation quotation)
			throws MalformedURLException, IOException, DocumentException {
		Font dearSirFont = FontFactory.getFont(fontLocation, 12, Font.BOLD, Color.BLACK);
		Paragraph dearSir = new Paragraph();
		dearSir.setFont(dearSirFont);
		dearSir.add(quotation.getContent());
//		Font dearSirContentFont = FontFactory.getFont(fontLocation, 12, Font.NORMAL, Color.BLACK);
//		Paragraph dearSirContent = new Paragraph();
//		dearSirContent.setFont(dearSirContentFont);
//		dearSirContent.add("With reference to the above subject, we are herewith submitting our lowest quotation for above said work.");


		Font subjectFont = FontFactory.getFont(fontLocation, 12, Font.BOLD, Color.BLACK);
		Font subjectTextFont = FontFactory.getFont(fontLocation, 12, Font.NORMAL, Color.BLACK);

//		PdfPTable table = new PdfPTable(2);
//
//		table.setWidthPercentage(100);
//		table.setWidths(new float[] { 1.2f, 10});
//
//		PdfPCell subject = new PdfPCell();
//		subject.setHorizontalAlignment(Element.ALIGN_LEFT);
//		subject.setPhrase(new Phrase("Subject:", subjectFont));
//		subject.setBorder(0);
//
//		PdfPCell subjectText = new PdfPCell();
//		subjectText.setHorizontalAlignment(Element.ALIGN_LEFT);
//		subjectText.setPhrase(new Phrase(quotation.getSubject(), subjectTextFont));
//		subjectText.setBorder(0);
//
//		table.addCell(subject);
//		table.addCell(subjectText);
//		document.add(table);

		Paragraph para = new Paragraph();
		para.add(new Phrase("Subject: ", subjectFont));
		para.add(new Phrase(quotation.getSubject(), subjectTextFont));
		document.add(para);
		document.add(dearSir);
//		document.add(dearSirContent);

	}

	private void addClientDetails(Document document, PdfWriter writer, Quotation quotation)
			throws MalformedURLException, IOException, DocumentException {
		Paragraph clientDetails = new Paragraph();
		Font clientDetailsFont = FontFactory.getFont(fontLocation, 12, Font.BOLD, Color.BLACK);
		clientDetails.setFont(clientDetailsFont);
		clientDetails.add("To,\n");
		clientDetails.setAlignment(Element.ALIGN_LEFT);
		document.add(clientDetails);

		Paragraph clientDetailsText = new Paragraph();
		Font clientDetailsTextFont = FontFactory.getFont(fontLocation, 12, Color.BLACK);
		clientDetailsText.setFont(clientDetailsTextFont);
		clientDetailsText.add(quotation.getClientDetails().getClientName() + "\n");
		clientDetailsText.add(quotation.getClientDetails().getAddress() + "\n");
		if (quotation.getClientDetails().getAddressLine2() != null
				&& quotation.getClientDetails().getAddressLine2().trim().length() > 0)
			clientDetailsText.add(quotation.getClientDetails().getAddressLine2() + "\n");
		if (quotation.getClientDetails().getAddressLine3() != null
				&& quotation.getClientDetails().getAddressLine3().trim().length() > 0)
			clientDetailsText.add(quotation.getClientDetails().getAddressLine3() + "\n");
		document.add(clientDetailsText);

		document.add(new Paragraph("\n"));

		float startVerticalPostion = writer.getVerticalPosition(true);
		Paragraph clientDetailsContactText = new Paragraph();
		Font clientDetailsFirstLineTextFont = FontFactory.getFont(fontLocation, 12, Font.BOLD, Color.BLACK);
		clientDetailsContactText.add(new Phrase("Kind Attn: " + quotation.getClientDetails().getContactName() + "\n", clientDetailsFirstLineTextFont));
		clientDetailsContactText.add("Mobile: " + quotation.getClientDetails().getPhone() + "\n");
		clientDetailsContactText.add("Email: " + quotation.getClientDetails().getEmail() + "\n");
		if (quotation.getClientDetails().getPrNumber() != null
				&& quotation.getClientDetails().getPrNumber().trim().length() > 0)
			clientDetailsContactText.add("PR No.: " + quotation.getClientDetails().getPrNumber());
		document.add(clientDetailsContactText);

		float endVerticalPostion = writer.getVerticalPosition(true);
		com.lowagie.text.Rectangle rectangle = new com.lowagie.text.Rectangle(0, endVerticalPostion, 5, startVerticalPostion-6);
		rectangle.setBackgroundColor(Color.RED);
		writer.getDirectContent().rectangle(rectangle);
	}

//	private void addRefNumber(Document document, Quotation quotation)
//			throws MalformedURLException, IOException, DocumentException {
//		Paragraph refNumber = new Paragraph();
//		Font refNumberFont = FontFactory.getFont(fontLocation, 12, Color.BLACK);
//		refNumber.setFont(refNumberFont);
//		refNumber.add("Ref No: " + quotation.getRefNumber());
//		refNumber.setAlignment(Element.ALIGN_LEFT);
//		document.add(refNumber);
//	}

	private void addDate(Document document, Quotation quotation)
			throws MalformedURLException, IOException, DocumentException {

		float[] dateRefNoHeaderWidths = new float[] { 4, 4};
		PdfPTable dateRefNoHeaderTable = new PdfPTable(2);
		dateRefNoHeaderTable.setWidthPercentage(100);
		dateRefNoHeaderTable.setWidths(dateRefNoHeaderWidths);

		PdfPCell refNumberCell = new PdfPCell();
		refNumberCell.setBorder(0);
		refNumberCell.setPadding(7);
		refNumberCell.setHorizontalAlignment(Element.ALIGN_LEFT);

		Phrase refNumber = new Phrase();
		Font refNumberFont = FontFactory.getFont(fontLocation, 12, Color.BLACK);
		refNumber.setFont(refNumberFont);
		refNumber.add("Ref No: " + quotation.getRefNumber());
		refNumberCell.setPhrase(refNumber);
		dateRefNoHeaderTable.addCell(refNumberCell);


		PdfPCell dateCell = new PdfPCell();
		dateCell.setBorder(0);
		dateCell.setPadding(7);
		dateCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

		Phrase date = new Phrase();
		Font dateFont = FontFactory.getFont(fontLocation, 12, Color.BLACK);
		date.setFont(dateFont);
		date.add("Date : " + format.format(quotation.getCreatedDate()));
		dateCell.setPhrase(date);
		dateRefNoHeaderTable.addCell(dateCell);

		document.add(dateRefNoHeaderTable);
	}

	private void addHeader(Document document, Quotation quotation, Entity entity)
			throws MalformedURLException, IOException, DocumentException {

		Image entityImage = Image.getInstance(staticWebSiteURL + "/static/images/" + entity.getId() + "_header.png");
		//Image entityImage = Image.getInstance("src/main/resources/static/images/" + entity.getId() + "_header.png");

		if(entity.getId().equalsIgnoreCase("1")){
			entityImage.scalePercent(75f, 75f);
		}else {
			entityImage.scalePercent(60f, 60f);
		}
		//entityImage.scalePercent(75f, 75f);
		entityImage.setAlignment(Element.ALIGN_CENTER);
		document.add(entityImage);

//		document.add(new Paragraph("\n"));
		File file = new File("fonts");
		file.getAbsolutePath();
		Paragraph quotationHeading = new Paragraph();
		Font font = FontFactory.getFont(fontLocation, 14, Font.BOLD | Font.UNDERLINE);
		quotationHeading.setFont(font);
		quotationHeading.add(TypeOfOffer.getTypeOfOffer(quotation.getTypeOfOffer()).getOfferName());
		quotationHeading.setAlignment(Element.ALIGN_CENTER);
		document.add(quotationHeading);
	}

	private void addMotorDetails(PdfWriter writer, Document document, Quotation quotation)
			throws MalformedURLException, IOException, DocumentException {

//		Font scopeOfWorkFontHeading = FontFactory.getFont(fontLocation, 12, Font.BOLD | Font.UNDERLINE);
		Font motorDetailsFontHeading = FontFactory.getFont(fontLocation, 12, Font.BOLD, new Color(255, 255, 255));

		float[] motorDetailsheadingWidths = new float[] { 2.5f, 8};
		PdfPTable motorDetailsheadingTable = new PdfPTable(2);
		motorDetailsheadingTable.setWidthPercentage(100);
		motorDetailsheadingTable.setWidths(motorDetailsheadingWidths);

		PdfPCell motorDetailsHeading = new PdfPCell();
		motorDetailsHeading.setBorder(0);
		motorDetailsHeading.setPadding(7);
		motorDetailsHeading.setBackgroundColor(tableHeadingColor);

		motorDetailsHeading.setHorizontalAlignment(Element.ALIGN_CENTER);
		motorDetailsHeading.setPhrase(new Phrase("MOTOR DETAILS", motorDetailsFontHeading));
		motorDetailsheadingTable.addCell(motorDetailsHeading);

		PdfPCell motorDetailsHeadingEmptyCell = new PdfPCell();
		motorDetailsHeadingEmptyCell.setBorder(0);
		motorDetailsheadingTable.addCell(motorDetailsHeadingEmptyCell);

//		Paragraph motorDetailsHeading = new Paragraph();
//		motorDetailsHeading.setFont(scopeOfWorkFontHeading);
//		motorDetailsHeading.add("Motor Details\n");
//		motorDetailsHeading.setAlignment(Element.ALIGN_LEFT);
		document.add(motorDetailsheadingTable);

//		document.add(new Paragraph("\n"));

		float[] widths = new float[] { 3, 2, 2, 2f, 3f, 2.5f, 3 };

		addMotorDetailsTableHeader(writer, document, widths);
		addMotorDetailsRows(writer, document, widths, quotation);
	}

	private void addMotorDetailsTableHeader(PdfWriter writer, Document document, float[] widths)
			throws DocumentException {

		Font headerTextFont = FontFactory.getFont(fontLocation, 11, Font.BOLD,  new Color(255, 255, 255));

		PdfPTable table = new PdfPTable(7);
		table.setWidthPercentage(100);
		table.setWidths(widths);

		PdfPCell serialNo = new PdfPCell();
		serialNo.setBorderColor(Color.WHITE);
		serialNo.setPadding(7);
		serialNo.setBackgroundColor(headerBackground);
		serialNo.setHorizontalAlignment(Element.ALIGN_CENTER);
		serialNo.setBorderWidth(0);
//		serialNo.setBorderWidthBottom(2);
		serialNo.setNoWrap(true);
		serialNo.setPhrase(new Phrase("Sl No", headerTextFont));
		serialNo.setBackgroundColor(headerColor);
		table.addCell(serialNo);

		PdfPCell make = new PdfPCell();
		make.setBorderColor(Color.WHITE);
		make.setPadding(7);
		make.setBackgroundColor(headerBackground);
		make.setHorizontalAlignment(Element.ALIGN_CENTER);
		make.setBorderWidth(0);
//		make.setBorderWidthBottom(2);
		make.setPhrase(new Phrase("MAKE", headerTextFont));
		make.setBackgroundColor(headerColor);
		table.addCell(make);

		PdfPCell rating = new PdfPCell();
		rating.setBorderColor(Color.WHITE);
		rating.setPadding(7);
		rating.setBackgroundColor(headerBackground);
		rating.setHorizontalAlignment(Element.ALIGN_CENTER);
		rating.setBorderWidth(0);
//		rating.setBorderWidthBottom(2);
		rating.setPhrase(new Phrase("RATING", headerTextFont));
		rating.setBackgroundColor(headerColor);
		table.addCell(rating);

		PdfPCell rpm = new PdfPCell();
		rpm.setBorderColor(Color.WHITE);
		rpm.setPadding(7);
		rpm.setBackgroundColor(headerBackground);
		rpm.setHorizontalAlignment(Element.ALIGN_CENTER);
		rpm.setBorderWidth(0);
//		rpm.setBorderWidthBottom(2);
		rpm.setPhrase(new Phrase("RPM", headerTextFont));
		rpm.setBackgroundColor(headerColor);
		table.addCell(rpm);

		PdfPCell frame = new PdfPCell();
		frame.setBorderColor(Color.WHITE);
		frame.setPadding(7);
		frame.setBackgroundColor(headerBackground);
		frame.setHorizontalAlignment(Element.ALIGN_CENTER);
		frame.setBorderWidth(0);
//		frame.setBorderWidthBottom(2);
		frame.setPhrase(new Phrase("FRAME", headerTextFont));
		frame.setBackgroundColor(headerColor);
		table.addCell(frame);

		PdfPCell machineNumber = new PdfPCell();
		machineNumber.setBorderColor(Color.WHITE);
		machineNumber.setPadding(7);
		machineNumber.setBackgroundColor(headerBackground);
		machineNumber.setHorizontalAlignment(Element.ALIGN_CENTER);
		machineNumber.setBorderWidth(0);
//		machineNumber.setBorderWidthBottom(2);
		machineNumber.setPhrase(new Phrase("MACHINE NO", headerTextFont));
		machineNumber.setBackgroundColor(headerColor);
		table.addCell(machineNumber);

		PdfPCell addtionalDetails = new PdfPCell();
		addtionalDetails.setBorderColor(Color.WHITE);
		addtionalDetails.setPadding(7);
		addtionalDetails.setBackgroundColor(headerBackground);
		addtionalDetails.setHorizontalAlignment(Element.ALIGN_CENTER);
		addtionalDetails.setBorderWidth(0);
//		addtionalDetails.setBorderWidthBottom(2);
		addtionalDetails.setPhrase(new Phrase("Addtional Details", headerTextFont));
		addtionalDetails.setBackgroundColor(headerColor);
		table.addCell(addtionalDetails);

		PdfPCell hsnCode = new PdfPCell();
		hsnCode.setBorderColor(Color.WHITE);
		hsnCode.setPadding(7);
		hsnCode.setBackgroundColor(headerBackground);
		hsnCode.setHorizontalAlignment(Element.ALIGN_CENTER);
		hsnCode.setBorderWidth(0);
//		hsnCode.setBorderWidthBottom(2);
		hsnCode.setPhrase(new Phrase("HSN Code", headerTextFont));
		hsnCode.setBackgroundColor(headerColor);
//		table.addCell(hsnCode);



		document.add(table);
	}

	private void addMotorDetailsRows(PdfWriter writer, Document document, float[] widths, Quotation quotation)
			throws DocumentException {

		GrayColor bgColor = null;
		int i = 0;
		for (MotorDetails item : quotation.getMotorDetails()) {
			if (i++ % 2 == 0)
				bgColor = bgColorDark;
			else
				bgColor = bgColorLight;

			if (writer.getVerticalPosition(true) > 800) {
				addMotorDetailsTableHeader(writer, document, widths);
			}

			PdfPTable table = new PdfPTable(7);
			table.setWidthPercentage(100);
			table.setWidths(widths);

			PdfPCell serialNo = new PdfPCell();
			serialNo.setPadding(7);
			serialNo.setBorderColor(Color.WHITE);
			serialNo.setBackgroundColor(bgColor);
			serialNo.setHorizontalAlignment(Element.ALIGN_CENTER);
			serialNo.setPhrase(new Phrase(item.getSlno(), rowsTextFont));
			table.addCell(serialNo);

			PdfPCell make = new PdfPCell();
			make.setPadding(7);
			make.setBorderColor(Color.WHITE);
			make.setBackgroundColor(bgColor);
			make.setHorizontalAlignment(Element.ALIGN_CENTER);
			make.setPhrase(new Phrase(item.getMake(), rowsTextFont));
			table.addCell(make);

			PdfPCell rating = new PdfPCell();
			rating.setPadding(7);
			rating.setBorderColor(Color.WHITE);
			rating.setBackgroundColor(bgColor);
			rating.setHorizontalAlignment(Element.ALIGN_CENTER);
			rating.setPhrase(new Phrase(item.getRating(), rowsTextFont));
			table.addCell(rating);

			PdfPCell rpm = new PdfPCell();
			rpm.setPadding(7);
			rpm.setBorderColor(Color.WHITE);
			rpm.setBackgroundColor(bgColor);
			rpm.setHorizontalAlignment(Element.ALIGN_CENTER);
			rpm.setPhrase(new Phrase(item.getRpm(), rowsTextFont));
			table.addCell(rpm);

			PdfPCell frame = new PdfPCell();
			frame.setPadding(7);
			frame.setBorderColor(Color.WHITE);
			frame.setBackgroundColor(bgColor);
			frame.setHorizontalAlignment(Element.ALIGN_CENTER);
			frame.setPhrase(new Phrase(item.getFrame(), rowsTextFont));
			table.addCell(frame);

			PdfPCell machineNumber = new PdfPCell();
			machineNumber.setPadding(7);
			machineNumber.setBorderColor(Color.WHITE);
			machineNumber.setBackgroundColor(bgColor);
			machineNumber.setHorizontalAlignment(Element.ALIGN_CENTER);
			machineNumber.setPhrase(new Phrase(item.getMachineNumber(), rowsTextFont));
			table.addCell(machineNumber);

			PdfPCell hsnCode = new PdfPCell();
			hsnCode.setPadding(7);
			hsnCode.setBorderColor(Color.WHITE);
			hsnCode.setBackgroundColor(bgColor);
			hsnCode.setHorizontalAlignment(Element.ALIGN_CENTER);
			hsnCode.setPhrase(new Phrase(item.getHsnCode(), rowsTextFont));
//			table.addCell(hsnCode);
			PdfPCell additionalDetails = new PdfPCell();
			System.out.println("hello i am printing addrional details");
			additionalDetails.setPadding(7);
			additionalDetails.setBorderColor(Color.WHITE);
			additionalDetails.setBackgroundColor(bgColor);
			additionalDetails.setHorizontalAlignment(Element.ALIGN_CENTER);
			additionalDetails.setPhrase(new Phrase(item.getAdditionalDetails(), rowsTextFont));
			table.addCell(additionalDetails);



			document.add(table);
		}

	}

	private void addParticulars(PdfWriter writer, Document document, Quotation quotation)
			throws MalformedURLException, IOException, DocumentException {

//		PdfPTable particularsHeadingTable = new PdfPTable(2);
//		particularsHeadingTable.setHorizontalAlignment(Element.ALIGN_LEFT);
//		particularsHeadingTable.setWidthPercentage(50);
//		particularsHeadingTable.setWidths(new float[] { 2, 3 });
//
//		PdfPCell particularsHeading = new PdfPCell(new Phrase("Particulars", FontFactory.getFont(fontLocation, 12, Font.BOLD|Font.UNDERLINE)));
//		particularsHeading.setBorder(0);
//		particularsHeadingTable.addCell(particularsHeading);

		float[] tableWidths = new float[] { 2f, 10, 2, 1.5f, 2.9f, 3.5f };

		Font particularsFontHeading = FontFactory.getFont(fontLocation, 12, Font.BOLD, new Color(255, 255, 255));

		float[] particularsheadingWidths = new float[] { 2, 8};
		// Tanseer S M added comments
		PdfPTable particularsHeadingTable = new PdfPTable(2);
		particularsHeadingTable.setWidthPercentage(100);
		particularsHeadingTable.setWidths(particularsheadingWidths);

		PdfPCell particularsHeading = new PdfPCell();
		particularsHeading.setBorder(0);
		particularsHeading.setPadding(7);
		particularsHeading.setBackgroundColor(tableHeadingColor);

		particularsHeading.setHorizontalAlignment(Element.ALIGN_CENTER);
		particularsHeading.setPhrase(new Phrase("PARTICULARS", particularsFontHeading));
		particularsHeadingTable.addCell(particularsHeading);

		PdfPCell motorDetailsHeadingEmptyCell = new PdfPCell();
		motorDetailsHeadingEmptyCell.setBorder(0);
		particularsHeadingTable.addCell(motorDetailsHeadingEmptyCell);


//		Paragraph particularsHeading = new Paragraph();

//		particularsHeading.setFont(particularsFontHeading);
//		particularsHeading.add("Particulars\n");
//		particularsHeading.setAlignment(Element.ALIGN_LEFT);
//
//		if (writer.getVerticalPosition(true) <= 160) {
//			document.newPage();
//		}

		document.add(particularsHeadingTable); // Tanseer S M added comment remove whebne not working

//		PdfPCell particularsHeadingText = new PdfPCell(particularsHeading);
//		particularsHeadingText.setBorder(0);
//		particularsHeadingText.setPadding(7);
//		particularsHeadingText.setColspan(5);
//		particularsHeadingText.setBackgroundColor(bgColorTotal);
//		particularsHeadingText.setHorizontalAlignment(Element.ALIGN_LEFT);
//		particularsHeadingText.setVerticalAlignment(Element.ALIGN_CENTER);
//		particularsHeadingText.setColspan(6);
//		table.addCell(particularsHeadingText);

//		document.add(new Paragraph("\n"));
//
//		Paragraph particularsHeading = new Paragraph();
//		Font scopeOfWorkFontHeading = FontFactory.getFont(fontLocation, 12, Font.BOLD|Font.UNDERLINE);
//		particularsHeading.setFont(scopeOfWorkFontHeading);
//		particularsHeading.add("Particulars\n");
//		particularsHeading.setAlignment(Element.ALIGN_LEFT);
//		document.add(particularsHeadingTable);

		addParticularsTableHeader(writer, document, tableWidths); //Tanseer S M added comnets
		if(quotation.getQuotationParticulars().getQuotationParticularItems()!=null && quotation.getQuotationParticulars().getQuotationParticularItems().size()>0){
			addParticularsRows(writer, document, tableWidths, quotation);
		}
		document.add(new Paragraph("\n"));
		if(quotation.getQuotationParticulars().getQuotationParticularGroups()!=null && quotation.getQuotationParticulars().getQuotationParticularGroups().size()>0){
			addParticularsRowsForGroups(writer, document, tableWidths, quotation);
		}


		PdfPTable table = new PdfPTable(6);
		table.setWidthPercentage(100);
		table.setWidths(tableWidths);

		String finalStringTotal = String.format("Total");
		PdfPCell particularsTotalText = new PdfPCell(
				new Phrase(finalStringTotal, FontFactory.getFont(fontLocation, 12, Font.BOLD)));
		particularsTotalText.setBorder(0);
		particularsTotalText.setPadding(7);
		particularsTotalText.setColspan(5);
		particularsTotalText.setBackgroundColor(bgColorTotal);
		particularsTotalText.setHorizontalAlignment(Element.ALIGN_CENTER);
		particularsTotalText.setVerticalAlignment(Element.ALIGN_CENTER);
		table.addCell(particularsTotalText);

		String finalString = String.format("%.2f", getTotalAmout(quotation));
		PdfPCell particularsTotalAmount = new PdfPCell(
				new Phrase(finalString, FontFactory.getFont(fontLocation, 12, Font.BOLD)));
		particularsTotalAmount.setBorder(0);
		particularsTotalAmount.setVerticalAlignment(Element.ALIGN_RIGHT);
		particularsTotalAmount.setPadding(5);
		particularsTotalAmount.setBackgroundColor(bgColorTotal);
		table.addCell(particularsTotalAmount);

		if(quotation.getQuotationParticulars().getQuotationParticularItems()!=null && quotation.getQuotationParticulars().getQuotationParticularItems().size()>0
				&& (quotation.getQuotationParticulars().getQuotationParticularGroups()==null || quotation.getQuotationParticulars().getQuotationParticularGroups().size()<=0))
			document.add(table);
	}

	private void addParticularsTableHeader(PdfWriter writer, Document document, float[] widths)
			throws DocumentException {



		if (writer.getVerticalPosition(true) <= 90) {
//			document.newPage();
		}

		Font headerTextFont = FontFactory.getFont(fontLocation, 11, Font.BOLD,  new Color(255, 255, 255));

		PdfPTable table = new PdfPTable(6);
		table.setWidthPercentage(100);
		table.setWidths(widths);

		PdfPCell serialNo = new PdfPCell();
		serialNo.setBorderColor(Color.WHITE);
		serialNo.setPadding(7);
		serialNo.setBackgroundColor(headerBackground);
		serialNo.setHorizontalAlignment(Element.ALIGN_CENTER);
		serialNo.setBorderWidth(0);
//		serialNo.setBorderWidthBottom(2);
		serialNo.setNoWrap(true);
		serialNo.setPhrase(new Phrase("Sl No", headerTextFont));
		serialNo.setBackgroundColor(headerColor);
		table.addCell(serialNo);

		PdfPCell particulars = new PdfPCell();
		particulars.setPadding(7);
		particulars.setBorderColor(Color.WHITE);
		particulars.setBackgroundColor(headerBackground);
//		particulars.setBorderWidthBottom(2);
		particulars.setBorderWidth(0);
		particulars.setHorizontalAlignment(Element.ALIGN_CENTER);
		particulars.setPhrase(new Phrase("PARTICULARS", headerTextFont));
		particulars.setBackgroundColor(headerColor);
		table.addCell(particulars);

		PdfPCell unit = new PdfPCell();
		unit.setPadding(7);
		unit.setBorderColor(Color.WHITE);
		unit.setBackgroundColor(headerBackground);
//		unit.setBorderWidthBottom(2);
		unit.setHorizontalAlignment(Element.ALIGN_CENTER);
		unit.setBorderWidth(0);
		unit.setPhrase(new Phrase("UNIT", headerTextFont));
		unit.setBackgroundColor(headerColor);
		table.addCell(unit);

		PdfPCell quantity = new PdfPCell();
		quantity.setPadding(7);
		quantity.setBorderColor(Color.WHITE);
		quantity.setNoWrap(true);
		quantity.setBackgroundColor(headerBackground);
//		quantity.setBorderWidthBottom(2);
		quantity.setHorizontalAlignment(Element.ALIGN_CENTER);
		quantity.setBorderWidth(0);
		quantity.setPhrase(new Phrase("QTY", headerTextFont));
		quantity.setBackgroundColor(headerColor);
		table.addCell(quantity);

		PdfPCell rate = new PdfPCell();
		rate.setPadding(7);
		rate.setBorderColor(Color.WHITE);
		rate.setBackgroundColor(headerBackground);
//		rate.setBorderWidthBottom(2);
		rate.setHorizontalAlignment(Element.ALIGN_CENTER);
		rate.setBorderWidth(0);
		rate.setPhrase(new Phrase("RATE", headerTextFont));
		rate.setBackgroundColor(headerColor);
		table.addCell(rate);

		PdfPCell amount = new PdfPCell();
		amount.setPadding(7);
		amount.setBorderColor(Color.WHITE);
		amount.setNoWrap(true);
		amount.setBackgroundColor(headerBackground);
//		amount.setBorderWidthBottom(2);
		amount.setHorizontalAlignment(Element.ALIGN_CENTER);
		amount.setBorderWidth(0);
		amount.setPhrase(new Phrase("AMOUNT", headerTextFont));
		amount.setBackgroundColor(headerColor);
		table.addCell(amount);
		document.add(table);
	}

	private void addBorderToCell(PdfPCell cell) {
		boolean addBorders = true;
		int borderWidth = 2;
		if(addBorders) {
			cell.setBorderColor(Color.lightGray);
			cell.setBorderWidth(borderWidth);
		}
	}

	private void addParticularsRowsForGroups(PdfWriter writer, Document document, float[] widths, Quotation quotation)
			throws DocumentException {

		QuotationParticulars particulars = quotation.getQuotationParticulars();
		String groupNames = "";
		for(QuotationParticularGroups group: particulars.getQuotationParticularGroups()) {
			groupNames = groupNames + group.getName() +", ";
			PdfPTable groupTableForText = new PdfPTable(2);
			groupTableForText.setWidthPercentage(100);
			groupTableForText.setWidths(new int[] { 9, 91});

			PdfPCell emptyGroupTextCell = new PdfPCell();
			emptyGroupTextCell.setPadding(7);
			emptyGroupTextCell.setBorderColor(Color.WHITE);
			emptyGroupTextCell.setBackgroundColor(bgColorLight);
			emptyGroupTextCell.setHorizontalAlignment(Element.ALIGN_CENTER);
			addBorderToCell(emptyGroupTextCell);

			boolean isFirst = true;
			for(QuotationParticularGroupText text:group.getQuotationParticularGroupTexts()) {

				PdfPCell groupText = new PdfPCell();
				groupText.setPadding(7);
				groupText.setBorderColor(Color.WHITE);
				groupText.setBackgroundColor(bgColorLight);
				groupText.setHorizontalAlignment(Element.ALIGN_CENTER);
				groupText.setPhrase(new Phrase(text.getText(), rowsTextFont));
				addBorderToCell(groupText);
				if(isFirst) {
					emptyGroupTextCell.setPhrase(new Phrase(group.getName()));
					isFirst = false;
				}else {
					emptyGroupTextCell.setPhrase(null);
				}
				groupTableForText.addCell(emptyGroupTextCell);
				groupTableForText.addCell(groupText);
				groupTableForText.completeRow();
			}
			document.add(groupTableForText);

			GrayColor bgColor = bgColorLight;

			for (QuotationParticularItems item : group.getQuotationParticularItems()) {

				if ((writer.getVerticalPosition(true) * 100 / writer.getPageSize().getHeight()) < 8) {
	//			if (writer.getVerticalPosition(true) <= 10) {
					document.newPage();
				}
				// Tanseer S M added comments
				//if ((writer.getVerticalPosition(true) * 100 / writer.getPageSize().getHeight()) > 90) {
				//	addParticularsTableHeader(writer, document, widths);
				//}
				if (writer.getVerticalPosition(true) < 100) {
					document.newPage();
					addParticularsTableHeader(writer, document, widths);
				}



				PdfPTable table = new PdfPTable(6);
				table.setWidthPercentage(100);
				table.setWidths(widths);

				PdfPCell serialNumber = new PdfPCell();
				serialNumber.setPadding(7);
				serialNumber.setBorderColor(Color.WHITE);
				serialNumber.setBackgroundColor(bgColor);
				serialNumber.setHorizontalAlignment(Element.ALIGN_CENTER);
				serialNumber.setPhrase(new Phrase(String.valueOf(item.getSerialNumber()), rowsTextFont));
				addBorderToCell(serialNumber);

				table.addCell(serialNumber);

				PdfPCell particularsText = new PdfPCell();
				particularsText.setPadding(7);
				particularsText.setBorderColor(Color.WHITE);
				particularsText.setBackgroundColor(bgColor);
				particularsText.setHorizontalAlignment(Element.ALIGN_LEFT);
				particularsText.setPhrase(new Phrase(item.getParticulars(), rowsTextFont));
				addBorderToCell(particularsText);
				table.addCell(particularsText);

				PdfPCell uom = new PdfPCell();
				uom.setPadding(7);
				uom.setBorderColor(Color.WHITE);
				uom.setBackgroundColor(bgColor);
				uom.setHorizontalAlignment(Element.ALIGN_CENTER);
				uom.setPhrase(new Phrase(item.getUom(), rowsTextFont));
				addBorderToCell(uom);
				table.addCell(uom);

				PdfPCell quantity = new PdfPCell();
				quantity.setPadding(7);
				quantity.setBorderColor(Color.WHITE);
				quantity.setBackgroundColor(bgColor);
				quantity.setHorizontalAlignment(Element.ALIGN_CENTER);
				quantity.setPhrase(new Phrase(String.valueOf(item.getQuantity()), rowsTextFont));
				addBorderToCell(quantity);
				table.addCell(quantity);

				PdfPCell rate = new PdfPCell();
				rate.setPadding(7);
				rate.setBorderColor(Color.WHITE);
				rate.setBackgroundColor(bgColor);
				rate.setPaddingRight(6);
				rate.setHorizontalAlignment(Element.ALIGN_RIGHT);
				rate.setPhrase(new Phrase(String.format("%.2f", item.getRate()), rowsTextFont));
				addBorderToCell(rate);
				table.addCell(rate);

				PdfPCell amount = new PdfPCell();
				amount.setPadding(7);
				amount.setBorderColor(Color.WHITE);
				amount.setBackgroundColor(bgColor);
				amount.setPaddingRight(6);
				amount.setHorizontalAlignment(Element.ALIGN_RIGHT);
				amount.setPhrase(new Phrase(String.format("%.2f", item.getAmount()), rowsTextFont));
				addBorderToCell(amount);
				table.addCell(amount);

				document.add(table);
			}

			PdfPTable groupTableForGroupTotal = new PdfPTable(2);
			groupTableForGroupTotal.setWidthPercentage(100);
			groupTableForGroupTotal.setWidths(new int[] { 84, 16});

			PdfPCell groupTotalCellHeader = new PdfPCell();
			groupTotalCellHeader.setPadding(7);
			groupTotalCellHeader.setBorderColor(Color.WHITE);
			groupTotalCellHeader.setBackgroundColor(bgColorLight);
			groupTotalCellHeader.setHorizontalAlignment(Element.ALIGN_RIGHT);

			if((group.getTotalLabel()==null || group.getTotalLabel().trim().length()<=0) && (group.getGrandTotalLabel()==null || group.getGrandTotalLabel().trim().length()<=0))
				groupTotalCellHeader.setPhrase(new Phrase("Group "+group.getName()+" Total", rowsTextFont));
			else
				groupTotalCellHeader.setPhrase(new Phrase((group.getTotalLabel()==null || group.getTotalLabel().trim().length()<=0)?group.getGrandTotalLabel():group.getTotalLabel(), rowsTextFont));

			addBorderToCell(groupTotalCellHeader);
			groupTableForGroupTotal.addCell(groupTotalCellHeader);

			PdfPCell groupTotalCell = new PdfPCell();
			groupTotalCell.setPadding(7);
			groupTotalCell.setBorderColor(Color.WHITE);
			groupTotalCell.setBackgroundColor(bgColorLight);
			groupTotalCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
			if((group.getDiscountPercent()==null || group.getDiscountPercent()<=0)&&(group.getDiscountAmount()==null || group.getDiscountAmount()<=0)) {
				groupTotalCell.setPhrase(new Phrase(String.valueOf(group.getGrandTotal()), rowsTextFont));
			}else {
				groupTotalCell.setPhrase(new Phrase(String.valueOf(group.getTotal()), rowsTextFont));
			}
			addBorderToCell(groupTotalCell);
			groupTableForGroupTotal.addCell(groupTotalCell);

			if((group.getDiscountPercent()!=null && group.getDiscountPercent()>0)||(group.getDiscountAmount()!=null && group.getDiscountAmount()>0)){
				PdfPCell groupDiscountCellHeader = new PdfPCell();
				groupDiscountCellHeader.setPadding(7);
				groupDiscountCellHeader.setBorderColor(Color.WHITE);
				groupDiscountCellHeader.setBackgroundColor(bgColorLight);
				groupDiscountCellHeader.setHorizontalAlignment(Element.ALIGN_RIGHT);
				addBorderToCell(groupDiscountCellHeader);
				if(group.getDiscountLabel() == null) {
					if(group.getDiscountPercent()!=null && group.getDiscountPercent()>0) {
						groupDiscountCellHeader.setPhrase(new Phrase("Discount "+group.getDiscountPercent()+" %", rowsTextFont));
					}else {
						groupDiscountCellHeader.setPhrase(new Phrase("Discount ", rowsTextFont));
					}
				}else {
					groupDiscountCellHeader.setPhrase(new Phrase(group.getDiscountLabel(), rowsTextFont));
				}

				groupTableForGroupTotal.addCell(groupDiscountCellHeader);

				PdfPCell groupDiscountCell = new PdfPCell();
				groupDiscountCell.setPadding(7);
				groupDiscountCell.setBorderColor(Color.WHITE);
				groupDiscountCell.setBackgroundColor(bgColorLight);
				groupDiscountCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
				addBorderToCell(groupDiscountCell);
				if(group.getDiscountPercent()!=null && group.getDiscountPercent()>0) {
					groupDiscountCell.setPhrase(new Phrase(String.valueOf(group.getTotal() * group.getDiscountPercent()/100d), rowsTextFont));
				}else {
					groupDiscountCell.setPhrase(new Phrase(String.valueOf(group.getDiscountAmount()), rowsTextFont));
				}

				groupTableForGroupTotal.addCell(groupDiscountCell);


				PdfPCell groupFinalTotalCellHeader = new PdfPCell();
				groupFinalTotalCellHeader.setPadding(7);
				groupFinalTotalCellHeader.setBorderColor(Color.WHITE);
				groupFinalTotalCellHeader.setBackgroundColor(bgColorLight);
				groupFinalTotalCellHeader.setHorizontalAlignment(Element.ALIGN_RIGHT);
				if(group.getGrandTotalLabel()==null)
					groupFinalTotalCellHeader.setPhrase(new Phrase("Group "+group.getName()+" Total after discount", rowsTextFont));
				else
					groupFinalTotalCellHeader.setPhrase(new Phrase(group.getGrandTotalLabel(), rowsTextFont));
				addBorderToCell(groupFinalTotalCellHeader);
				groupTableForGroupTotal.addCell(groupFinalTotalCellHeader);

				PdfPCell groupFinalTotalCell = new PdfPCell();
				groupFinalTotalCell.setPadding(7);
				groupFinalTotalCell.setBorderColor(Color.WHITE);
				groupFinalTotalCell.setBackgroundColor(bgColorLight);
				groupFinalTotalCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
				groupFinalTotalCell.setPhrase(new Phrase(String.valueOf(group.getGrandTotal()), rowsTextFont));
				addBorderToCell(groupFinalTotalCell);
				groupTableForGroupTotal.addCell(groupFinalTotalCell);
			}
			document.add(groupTableForGroupTotal);
		}

		PdfPTable allGroupsTable = new PdfPTable(2);
		allGroupsTable.setWidthPercentage(100);
		allGroupsTable.setWidths(new int[] { 84, 16});

		PdfPCell grandTotalTotalCellHeader = new PdfPCell();
		grandTotalTotalCellHeader.setPadding(7);
		grandTotalTotalCellHeader.setBorderColor(Color.WHITE);
		grandTotalTotalCellHeader.setBackgroundColor(bgColorLight);
		grandTotalTotalCellHeader.setHorizontalAlignment(Element.ALIGN_RIGHT);
		if((particulars.getTotalLabel()==null || particulars.getTotalLabel().trim().length()<=0) && (particulars.getGrandTotalLabel()==null || particulars.getGrandTotalLabel().trim().length()<=0))
			grandTotalTotalCellHeader.setPhrase(new Phrase("Grand Total ("+groupNames.substring(0,groupNames.length()-2)+")", rowsTextFont));
		else
			grandTotalTotalCellHeader.setPhrase(new Phrase((particulars.getTotalLabel()==null || particulars.getTotalLabel().trim().length()<=0)?particulars.getGrandTotalLabel():particulars.getTotalLabel(), rowsTextFont));
		addBorderToCell(grandTotalTotalCellHeader);
		allGroupsTable.addCell(grandTotalTotalCellHeader);

		PdfPCell grandTotalTotalCell = new PdfPCell();
		grandTotalTotalCell.setPadding(7);
		grandTotalTotalCell.setBorderColor(Color.WHITE);
		grandTotalTotalCell.setBackgroundColor(bgColorLight);
		grandTotalTotalCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
		grandTotalTotalCell.setPhrase(new Phrase(String.valueOf(particulars.getTotal()), rowsTextFont));
		addBorderToCell(grandTotalTotalCell);
		allGroupsTable.addCell(grandTotalTotalCell);

		if(particulars.getDeductions()!=null && particulars.getDeductions()>0) {
			PdfPCell grandTotalDeductionsCellHeader = new PdfPCell();
			grandTotalDeductionsCellHeader.setPadding(7);
			grandTotalDeductionsCellHeader.setBorderColor(Color.WHITE);
			grandTotalDeductionsCellHeader.setBackgroundColor(bgColorLight);
			grandTotalDeductionsCellHeader.setHorizontalAlignment(Element.ALIGN_RIGHT);
			if(particulars.getDeductionsLabel()==null)
				grandTotalDeductionsCellHeader.setPhrase(new Phrase("Deductions", rowsTextFont));
			else
				grandTotalDeductionsCellHeader.setPhrase(new Phrase(particulars.getDeductionsLabel(), rowsTextFont));
			addBorderToCell(grandTotalDeductionsCellHeader);
			allGroupsTable.addCell(grandTotalDeductionsCellHeader);

			PdfPCell grandTotalDeductionsCell = new PdfPCell();
			grandTotalDeductionsCell.setPadding(7);
			grandTotalDeductionsCell.setBorderColor(Color.WHITE);
			grandTotalDeductionsCell.setBackgroundColor(bgColorLight);
			grandTotalDeductionsCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
			grandTotalDeductionsCell.setPhrase(new Phrase(String.valueOf(particulars.getDeductions()), rowsTextFont));
			addBorderToCell(grandTotalDeductionsCell);
			allGroupsTable.addCell(grandTotalDeductionsCell);
		}

		if((particulars.getDiscountPercent()!=null && particulars.getDiscountPercent()>0)||(particulars.getDiscountAmount()!=null && particulars.getDiscountAmount()>0)){
			PdfPCell grandTotalDiscountCellHeader = new PdfPCell();
			grandTotalDiscountCellHeader.setPadding(7);
			grandTotalDiscountCellHeader.setBorderColor(Color.WHITE);
			grandTotalDiscountCellHeader.setBackgroundColor(bgColorLight);
			grandTotalDiscountCellHeader.setHorizontalAlignment(Element.ALIGN_RIGHT);
			addBorderToCell(grandTotalDiscountCellHeader);
			if(particulars.getDiscountLabel()==null) {
				if(particulars.getDiscountPercent()!=null) {
					grandTotalDiscountCellHeader.setPhrase(new Phrase("Discount "+particulars.getDiscountPercent()+" %", rowsTextFont));
				}else {
					grandTotalDiscountCellHeader.setPhrase(new Phrase("Discount", rowsTextFont));
				}
			}else
				grandTotalDiscountCellHeader.setPhrase(new Phrase(particulars.getDiscountLabel(), rowsTextFont));
			allGroupsTable.addCell(grandTotalDiscountCellHeader);

			PdfPCell grandTotalDiscountCell = new PdfPCell();
			grandTotalDiscountCell.setPadding(7);
			grandTotalDiscountCell.setBorderColor(Color.WHITE);
			grandTotalDiscountCell.setBackgroundColor(bgColorLight);
			grandTotalDiscountCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
			addBorderToCell(grandTotalDiscountCell);
			if(particulars.getDiscountPercent()!=null) {
				grandTotalDiscountCell.setPhrase(new Phrase(String.valueOf(particulars.getTotal() * particulars.getDiscountPercent()/100d), rowsTextFont));
			}else {
				grandTotalDiscountCell.setPhrase(new Phrase(String.valueOf(particulars.getDiscountAmount()), rowsTextFont));
			}
			allGroupsTable.addCell(grandTotalDiscountCell);
		}
		if((particulars.getDiscountPercent()!=null && particulars.getDiscountPercent()>0)||(particulars.getDiscountAmount()!=null && particulars.getDiscountAmount()>0)||(particulars.getDeductions()!=null && particulars.getDeductions()>0)){
			PdfPCell grandTotalFinalCellHeader = new PdfPCell();
			grandTotalFinalCellHeader.setPadding(7);
			grandTotalFinalCellHeader.setBorderColor(Color.WHITE);
			grandTotalFinalCellHeader.setBackgroundColor(bgColorLight);
			grandTotalFinalCellHeader.setHorizontalAlignment(Element.ALIGN_RIGHT);
			if(particulars.getGrandTotalLabel()==null)
				grandTotalFinalCellHeader.setPhrase(new Phrase("Grand Total after discount and deductions ", rowsTextFont));
			else
				grandTotalFinalCellHeader.setPhrase(new Phrase(particulars.getGrandTotalLabel(), rowsTextFont));
			addBorderToCell(grandTotalFinalCellHeader);
			allGroupsTable.addCell(grandTotalFinalCellHeader);
			//grand total after
			PdfPCell grandTotalFinalCell = new PdfPCell();
			grandTotalFinalCell.setPadding(7);
			grandTotalFinalCell.setBorderColor(Color.WHITE);
			grandTotalFinalCell.setBackgroundColor(bgColorLight);
			grandTotalFinalCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
			grandTotalFinalCell.setPhrase(new Phrase(String.valueOf(particulars.getGrandTotal()), rowsTextFont));
			addBorderToCell(grandTotalFinalCell);
			allGroupsTable.addCell(grandTotalFinalCell);
		}
		document.add(allGroupsTable);

	}

	private void addParticularsRows(PdfWriter writer, Document document, float[] widths, Quotation quotation)
			throws DocumentException {

		GrayColor bgColor = null;
		int i = 0;
		for (QuotationParticularItems item : quotation.getQuotationParticulars().getQuotationParticularItems()) {


			if ((writer.getVerticalPosition(true) * 100 / writer.getPageSize().getHeight()) < 8) {
//			if (writer.getVerticalPosition(true) <= 10) {
				document.newPage();
			}
			// Tanseer S M added comments
			//if ((writer.getVerticalPosition(true) * 100 / writer.getPageSize().getHeight()) > 90) {
			//	addParticularsTableHeader(writer, document, widths);
			//}
			if (writer.getVerticalPosition(true) < 100) {
				document.newPage();
				addParticularsTableHeader(writer, document, widths);
			}




			PdfPTable table = new PdfPTable(6);
			table.setWidthPercentage(100);
			table.setWidths(widths);

			if (i++ % 2 == 0)
				bgColor = bgColorDark;
			else
				bgColor = bgColorLight;

			PdfPCell serialNumber = new PdfPCell();
			serialNumber.setPadding(7);
			serialNumber.setBorderColor(Color.WHITE);
			serialNumber.setBackgroundColor(bgColor);
			serialNumber.setHorizontalAlignment(Element.ALIGN_CENTER);
			serialNumber.setPhrase(new Phrase(String.valueOf(item.getSerialNumber()), rowsTextFont));
			addBorderToCell(serialNumber);
			table.addCell(serialNumber);

			PdfPCell particulars = new PdfPCell();
			particulars.setPadding(7);
			particulars.setBorderColor(Color.WHITE);
			particulars.setBackgroundColor(bgColor);
			particulars.setHorizontalAlignment(Element.ALIGN_LEFT);
			particulars.setPhrase(new Phrase(item.getParticulars(), rowsTextFont));
			addBorderToCell(particulars);
			table.addCell(particulars);

			PdfPCell uom = new PdfPCell();
			uom.setPadding(7);
			uom.setBorderColor(Color.WHITE);
			uom.setBackgroundColor(bgColor);
			uom.setHorizontalAlignment(Element.ALIGN_CENTER);
			uom.setPhrase(new Phrase(item.getUom(), rowsTextFont));
			addBorderToCell(uom);
			table.addCell(uom);

			PdfPCell quantity = new PdfPCell();
			quantity.setPadding(7);
			quantity.setBorderColor(Color.WHITE);
			quantity.setBackgroundColor(bgColor);
			quantity.setHorizontalAlignment(Element.ALIGN_CENTER);
			quantity.setPhrase(new Phrase(String.valueOf(item.getQuantity()), rowsTextFont));
			addBorderToCell(quantity);
			table.addCell(quantity);

			PdfPCell rate = new PdfPCell();
			rate.setPadding(7);
			rate.setBorderColor(Color.WHITE);
			rate.setBackgroundColor(bgColor);
			rate.setPaddingRight(6);
			rate.setHorizontalAlignment(Element.ALIGN_RIGHT);
			rate.setPhrase(new Phrase(String.format("%.2f", item.getRate()), rowsTextFont));
			addBorderToCell(rate);
			table.addCell(rate);

			PdfPCell amount = new PdfPCell();
			amount.setPadding(7);
			amount.setBorderColor(Color.WHITE);
			amount.setBackgroundColor(bgColor);
			amount.setPaddingRight(6);
			amount.setHorizontalAlignment(Element.ALIGN_RIGHT);
			amount.setPhrase(new Phrase(String.format("%.2f", item.getAmount()), rowsTextFont));
			addBorderToCell(amount);
			table.addCell(amount);

			document.add(table);
		}

		QuotationParticulars particulars = quotation.getQuotationParticulars();

		PdfPTable allGroupsTable = new PdfPTable(2);
		allGroupsTable.setWidthPercentage(100);
		allGroupsTable.setWidths(new int[] { 84, 16});

		PdfPCell grandTotalTotalCellHeader = new PdfPCell();
		grandTotalTotalCellHeader.setPadding(7);
		grandTotalTotalCellHeader.setBorderColor(Color.WHITE);
		grandTotalTotalCellHeader.setBackgroundColor(bgColorLight);
		grandTotalTotalCellHeader.setHorizontalAlignment(Element.ALIGN_RIGHT);
		grandTotalTotalCellHeader.setPhrase(new Phrase("Grand Total", rowsTextFont));
		addBorderToCell(grandTotalTotalCellHeader);
		allGroupsTable.addCell(grandTotalTotalCellHeader);

		PdfPCell grandTotalTotalCell = new PdfPCell();
		grandTotalTotalCell.setPadding(7);
		grandTotalTotalCell.setBorderColor(Color.WHITE);
		grandTotalTotalCell.setBackgroundColor(bgColorLight);
		grandTotalTotalCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
		grandTotalTotalCell.setPhrase(new Phrase(String.valueOf(particulars.getTotal()), rowsTextFont));
		addBorderToCell(grandTotalTotalCell);
		allGroupsTable.addCell(grandTotalTotalCell);

		if((particulars.getDeductions()!=null && particulars.getDeductions()>0)) {
			PdfPCell grandTotalDeductionsCellHeader = new PdfPCell();
			grandTotalDeductionsCellHeader.setPadding(7);
			grandTotalDeductionsCellHeader.setBorderColor(Color.WHITE);
			grandTotalDeductionsCellHeader.setBackgroundColor(bgColorLight);
			grandTotalDeductionsCellHeader.setHorizontalAlignment(Element.ALIGN_RIGHT);
			grandTotalDeductionsCellHeader.setPhrase(new Phrase("Deductions", rowsTextFont));
			addBorderToCell(grandTotalDeductionsCellHeader);
			allGroupsTable.addCell(grandTotalDeductionsCellHeader);

			PdfPCell grandTotalDeductionsCell = new PdfPCell();
			grandTotalDeductionsCell.setPadding(7);
			grandTotalDeductionsCell.setBorderColor(Color.WHITE);
			grandTotalDeductionsCell.setBackgroundColor(bgColorLight);
			grandTotalDeductionsCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
			grandTotalDeductionsCell.setPhrase(new Phrase(String.valueOf(particulars.getDeductions()), rowsTextFont));
			addBorderToCell(grandTotalDeductionsCell);
			allGroupsTable.addCell(grandTotalDeductionsCell);
		}

		if((particulars.getDiscountPercent()!=null && particulars.getDiscountPercent()>0)||(particulars.getDiscountAmount()!=null && particulars.getDiscountAmount()>0)) {

			PdfPCell grandTotalDiscountCellHeader = new PdfPCell();
			grandTotalDiscountCellHeader.setPadding(7);
			grandTotalDiscountCellHeader.setBorderColor(Color.WHITE);
			grandTotalDiscountCellHeader.setBackgroundColor(bgColorLight);
			grandTotalDiscountCellHeader.setHorizontalAlignment(Element.ALIGN_RIGHT);
			addBorderToCell(grandTotalDiscountCellHeader);
			if(particulars.getDiscountPercent()!=null) {
				grandTotalDiscountCellHeader.setPhrase(new Phrase("Discount "+particulars.getDiscountPercent()+" %", rowsTextFont));
			}else {
				grandTotalDiscountCellHeader.setPhrase(new Phrase("Discount", rowsTextFont));
			}
			allGroupsTable.addCell(grandTotalDiscountCellHeader);

			PdfPCell grandTotalDiscountCell = new PdfPCell();
			grandTotalDiscountCell.setPadding(7);
			grandTotalDiscountCell.setBorderColor(Color.WHITE);
			grandTotalDiscountCell.setBackgroundColor(bgColorLight);
			grandTotalDiscountCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
			addBorderToCell(grandTotalDiscountCell);
			if(particulars.getDiscountPercent()!=null) {
				grandTotalDiscountCell.setPhrase(new Phrase(String.valueOf(particulars.getDiscountPercent()), rowsTextFont));
			}else {
				grandTotalDiscountCell.setPhrase(new Phrase(String.valueOf(particulars.getDiscountAmount()), rowsTextFont));
			}
			allGroupsTable.addCell(grandTotalDiscountCell);
		}
		PdfPCell grandTotalFinalCellHeader = new PdfPCell();
		grandTotalFinalCellHeader.setPadding(7);
		grandTotalFinalCellHeader.setBorderColor(Color.WHITE);
		grandTotalFinalCellHeader.setBackgroundColor(bgColorLight);
		grandTotalFinalCellHeader.setHorizontalAlignment(Element.ALIGN_RIGHT);
		grandTotalFinalCellHeader.setPhrase(new Phrase("Grand Total after discount and deductions ", rowsTextFont));
		addBorderToCell(grandTotalFinalCellHeader);
		allGroupsTable.addCell(grandTotalFinalCellHeader);
		// grand total fix, client doesnot need
		//newly added
		/*
		if(particulars.getDiscountPercent()>0 || particulars.getDiscountAmount()>0) {
			PdfPCell grandTotalFinalCell = new PdfPCell();
			grandTotalFinalCell.setPadding(7);
			grandTotalFinalCell.setBorderColor(Color.WHITE);
			grandTotalFinalCell.setBackgroundColor(bgColorLight);
			grandTotalFinalCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
			grandTotalFinalCell.setPhrase(new Phrase(String.valueOf(particulars.getGrandTotal()), rowsTextFont));
			addBorderToCell(grandTotalFinalCell);
			allGroupsTable.addCell(grandTotalFinalCell);
		}*/
		PdfPCell grandTotalFinalCell = new PdfPCell();

		grandTotalFinalCell.setPadding(7);
		grandTotalFinalCell.setBorderColor(Color.WHITE);
		grandTotalFinalCell.setBackgroundColor(bgColorLight);
		grandTotalFinalCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
		grandTotalFinalCell.setPhrase(new Phrase(String.valueOf(particulars.getGrandTotal()), rowsTextFont));
		addBorderToCell(grandTotalFinalCell);
		allGroupsTable.addCell(grandTotalFinalCell);



		//checking fix
		if(particulars.getQuotationParticularGroups()==null || particulars.getQuotationParticularGroups().size()<=0)
			document.add(allGroupsTable);
	}

}
