package com.bms.bmsapi.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.bms.bmsapi.dto.TermsAndConditionsDTO;
import com.bms.service.TermsAndConditionsService;

@RestController
public class TermsAndConditionsController {

	@Autowired
	TermsAndConditionsService termsAndConditionsService;
	
	@GetMapping("/tnc/list")
	public List<TermsAndConditionsDTO> getTermsAndConditionsList() {
		return termsAndConditionsService.getTermsAndConditionsList();
	}
	
	@PostMapping("/tnc")
	public void createTermsAndConditions(@RequestBody TermsAndConditionsDTO termsAndConditionsDTO) {
		termsAndConditionsService.createTermsAndConditions(termsAndConditionsDTO);
	}
	
	@PutMapping("/tnc")
	public void updateTermsAndConditions(@RequestBody TermsAndConditionsDTO termsAndConditionsDTO) {
		termsAndConditionsService.updateTermsAndConditions(termsAndConditionsDTO);
	}
	
	@DeleteMapping("/tnc/{tncID}")
	public void deleteTermsAndConditions(@PathVariable Integer tncID) {
		termsAndConditionsService.deleteTermsAndConditions(tncID);
	}
}