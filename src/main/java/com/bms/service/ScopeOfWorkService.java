package com.bms.service;

import java.util.List;

import com.bms.bmsapi.dto.ScopeOfWorkDTO;

public interface ScopeOfWorkService {

	public List<ScopeOfWorkDTO> getScopeOfWorks();
	
	public void updateScopeOfWork(ScopeOfWorkDTO scopeOfWorkDTO);
	
	public void createScopeOfWork(ScopeOfWorkDTO scopeOfWorkDTO);
	
	public ScopeOfWorkDTO getScopeOfWork(Integer ScopeOfWorkDTO) throws NoDataFoundException;
	
	public void deleteScopeOfWork(Integer scopeOfWorkID);
}
