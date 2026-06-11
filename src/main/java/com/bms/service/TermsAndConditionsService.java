package com.bms.service;

import java.util.List;

import com.bms.bmsapi.dto.TermsAndConditionsDTO;

public interface TermsAndConditionsService {

	public List<TermsAndConditionsDTO> getTermsAndConditionsList();
	
	public void updateTermsAndConditions(TermsAndConditionsDTO termsAndConditionsDTO);
	
	public void createTermsAndConditions(TermsAndConditionsDTO termsAndConditionsDTO);
	
	public TermsAndConditionsDTO getTermsAndConditions(Integer termsAndConditionsID) throws NoDataFoundException;
	
	public void deleteTermsAndConditions(Integer termsAndConditionsID);
}
