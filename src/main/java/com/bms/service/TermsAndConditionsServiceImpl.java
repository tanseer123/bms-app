package com.bms.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bms.bmsapi.dto.TermsAndConditionsDTO;
import com.bms.bmsapi.repository.TermsAndConditionsRepository;
import com.bms.bmsapi.repository.model.TermsAndConditions;

@Service
public class TermsAndConditionsServiceImpl implements TermsAndConditionsService{

	@Autowired
	private TermsAndConditionsRepository termsAndConditionsRepository;
	
	@Override
	public void deleteTermsAndConditions(Integer termsAndConditionsID) {
		Optional<TermsAndConditions> optional = termsAndConditionsRepository.findById(termsAndConditionsID); 
		if(optional.isPresent()) {
			termsAndConditionsRepository.delete(optional.get());
		}
	}
	
	@Override
	public List<TermsAndConditionsDTO> getTermsAndConditionsList(){
		List<TermsAndConditions> termsAndConditionsDetails = termsAndConditionsRepository.findAll();
		List<TermsAndConditionsDTO> TermsAndConditionsList = new ArrayList<TermsAndConditionsDTO>(termsAndConditionsDetails.size());
		termsAndConditionsDetails.forEach(termsAndConditions->{
			TermsAndConditionsList.add(new TermsAndConditionsDTO(termsAndConditions.getTermsAndConditionsID(), termsAndConditions.getTermsAndConditionsName(), termsAndConditions.getTermsAndConditions()));
		});
		
		return TermsAndConditionsList;
	}
	
	@Override
	public void updateTermsAndConditions(TermsAndConditionsDTO termsAndConditionsDTO) {
		TermsAndConditions termsAndConditionsDetails = new TermsAndConditions(termsAndConditionsDTO.getTermsAndConditionsID(), termsAndConditionsDTO.getTermsAndConditionsName(), termsAndConditionsDTO.getTermsAndConditions());
		termsAndConditionsRepository.save(termsAndConditionsDetails);
	}
	
	@Override
	public void createTermsAndConditions(TermsAndConditionsDTO termsAndConditionsDTO) {
		TermsAndConditions termsAndConditionsDetails = new TermsAndConditions(null, termsAndConditionsDTO.getTermsAndConditionsName(), termsAndConditionsDTO.getTermsAndConditions());
		termsAndConditionsRepository.save(termsAndConditionsDetails);
	}
	
	@Override
	public TermsAndConditionsDTO getTermsAndConditions(Integer termsAndConditionsID) throws NoDataFoundException{
		Optional<TermsAndConditions> termsAndConditions = termsAndConditionsRepository.findById(termsAndConditionsID);
		if(termsAndConditions.isPresent()) {
			TermsAndConditions termsAndConditionsDetails = termsAndConditions.get();
			return new TermsAndConditionsDTO(termsAndConditionsDetails.getTermsAndConditionsID(), termsAndConditionsDetails.getTermsAndConditionsName(), termsAndConditionsDetails.getTermsAndConditions());
		}
		throw new NoDataFoundException("Scope of Work not found with ID "+ termsAndConditionsID);
	}
}