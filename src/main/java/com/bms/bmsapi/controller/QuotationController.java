package com.bms.bmsapi.controller;

import java.io.ByteArrayInputStream;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bms.bmsapi.dto.ExportDO;
import com.bms.bmsapi.dto.QuotationDTO;
import com.bms.service.BMSServiceException;
import com.bms.service.NoDataFoundException;
import com.bms.service.QuotationService;

import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
public class QuotationController {

	@Autowired
	QuotationService quotationService;

	@GetMapping("/quotation")
	public List<QuotationDTO> quotationList() {
		System.out.println("hello this is quotationList");
		return quotationService.getQuotations();
	}

	@GetMapping("/quotation/{quotationID}")
	public QuotationDTO getQuotation(@PathVariable Integer quotationID) throws NoDataFoundException {
		return quotationService.getQuotation(quotationID);
	}

	@PostMapping("/quotation")
	public QuotationDTO addQuotation(@RequestBody QuotationDTO quotationDTO)  throws BMSServiceException{
		System.out.println("hello this is "+quotationDTO);
		return quotationService.createQuotation(quotationDTO);
	}

	@PutMapping("/quotation")
	public QuotationDTO updateQuotation(@RequestBody QuotationDTO quotationDTO)  throws BMSServiceException,NoDataFoundException{
		return quotationService.updateQuotation(quotationDTO);
	}

	@GetMapping("/quotation/{quotationID}/export")
	public ResponseEntity<InputStreamResource> updateQuotation(@PathVariable Integer quotationID, @RequestParam(value="type", required=false) String type) throws Exception {
		ExportDO exportDO = null;
		HttpHeaders headers = new HttpHeaders();
		
		try {
			exportDO = quotationService.exportQuotation(quotationID, type);
		} catch (NoDataFoundException e) {
			log.error("Quotation not Found with ID: "+quotationID);
			headers.setContentType(MediaType.TEXT_PLAIN);			
			headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");			
			return new ResponseEntity<InputStreamResource>(new InputStreamResource(new ByteArrayInputStream(e.getMessage().getBytes())),
					headers, HttpStatus.BAD_REQUEST);
		} catch (Exception e) {
			log.error("Error exporting quotation with ID:"+quotationID, e);
			headers.setContentType(MediaType.TEXT_PLAIN);			
			headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");			
			return new ResponseEntity<InputStreamResource>(new InputStreamResource(new ByteArrayInputStream(e.getMessage().getBytes())),
					headers, HttpStatus.INTERNAL_SERVER_ERROR);
		}
		if(exportDO.getFileName().endsWith("pdf")) 
			headers.setContentType(MediaType.APPLICATION_PDF);
		else
			headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
			
		
		String filename = exportDO.getFileName();
		headers.setContentDispositionFormData(filename, filename);
		headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");
		headers.setContentLength(exportDO.getOutputStream().size());
//	    ResponseEntity<byte[]> response = new ResponseEntity<>(stream.toByteArray(), headers, HttpStatus.OK);
		return new ResponseEntity<InputStreamResource>(new InputStreamResource(new ByteArrayInputStream(exportDO.getOutputStream().toByteArray())), headers,
				HttpStatus.OK);

	}

}