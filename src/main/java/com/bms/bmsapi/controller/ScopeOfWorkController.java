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

import com.bms.bmsapi.dto.ScopeOfWorkDTO;
import com.bms.service.ScopeOfWorkService;

@RestController
public class ScopeOfWorkController {

	@Autowired
	ScopeOfWorkService scopeOfWorkService;
	
	@GetMapping("/sow/list")
	public List<ScopeOfWorkDTO> getScopesOfWorkList() {
		return scopeOfWorkService.getScopeOfWorks();
	}
	
	@PutMapping("/sow")
	public void updateScopeOfWork(@RequestBody ScopeOfWorkDTO scopeOfWorkDTO) {
		scopeOfWorkService.updateScopeOfWork(scopeOfWorkDTO);
	}
	
	@PostMapping("/sow")
	public void createScopeOfWork(@RequestBody ScopeOfWorkDTO scopeOfWorkDTO) {
		scopeOfWorkService.createScopeOfWork(scopeOfWorkDTO);
	}
	
	@DeleteMapping("/sow/{scopeOfWorkID}")
	public void deleteScopeOfWork(@PathVariable Integer scopeOfWorkID) {
		scopeOfWorkService.deleteScopeOfWork(scopeOfWorkID);
	}
}