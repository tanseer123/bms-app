package com.bms.service;

import java.util.List;

import com.bms.bmsapi.dto.ExportDO;
import com.bms.bmsapi.dto.QuotationDTO;


public interface QuotationService {

	public ExportDO exportQuotation(int quotationID, String type) throws NoDataFoundException, Exception;
	
	public List<QuotationDTO> getQuotations();
	
	public QuotationDTO getQuotation(Integer quotationID) throws NoDataFoundException;
	
	public QuotationDTO createQuotation(QuotationDTO quotationDTO) throws BMSServiceException;
	
	public QuotationDTO updateQuotation(QuotationDTO quotationDTO) throws BMSServiceException,NoDataFoundException;
	
}
