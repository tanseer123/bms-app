package com.bms.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bms.bmsapi.dto.ScopeOfWorkDTO;
import com.bms.bmsapi.repository.ScopeOfWorkRepository;
import com.bms.bmsapi.repository.model.ScopeOfWork;

@Service
public class ScopeOfWorkServiceImpl implements ScopeOfWorkService{

	@Autowired
	private ScopeOfWorkRepository scopeOfWorkRepository;
	
	@Override
	public void deleteScopeOfWork(Integer scopeOfWorkID) {
		Optional<ScopeOfWork> optional = scopeOfWorkRepository.findById(scopeOfWorkID); 
		if(optional.isPresent()) {
			scopeOfWorkRepository.delete(optional.get());
		}
	}
	
	@Override
	public List<ScopeOfWorkDTO> getScopeOfWorks(){
		List<ScopeOfWork> scopeOfWorkDetails = scopeOfWorkRepository.findAll();
		List<ScopeOfWorkDTO> scopeOfWorks = new ArrayList<ScopeOfWorkDTO>(scopeOfWorkDetails.size());
		scopeOfWorkDetails.forEach(scopeOfWork->{
			scopeOfWorks.add(new ScopeOfWorkDTO(scopeOfWork.getScopeOfWorkID(), scopeOfWork.getScopeOfWorkName(), scopeOfWork.getScopeOfWork()));
		});
		
		return scopeOfWorks;
	}
	
	@Override
	public void updateScopeOfWork(ScopeOfWorkDTO scopeOfWorkDTO) {
		ScopeOfWork scopeofWorkDetails = new ScopeOfWork(scopeOfWorkDTO.getScopeOfWorkID(), scopeOfWorkDTO.getScopeOfWorkName(), scopeOfWorkDTO.getScopeOfWork());
		scopeOfWorkRepository.save(scopeofWorkDetails);
	}
	
	@Override
	public void createScopeOfWork(ScopeOfWorkDTO scopeOfWorkDTO) {
		ScopeOfWork scopeofWorkDetails = new ScopeOfWork(null, scopeOfWorkDTO.getScopeOfWorkName(), scopeOfWorkDTO.getScopeOfWork());
		scopeOfWorkRepository.save(scopeofWorkDetails);
	}
	
	@Override
	public ScopeOfWorkDTO getScopeOfWork(Integer scopeOfWorkID) throws NoDataFoundException{
		Optional<ScopeOfWork> scopeOfWork = scopeOfWorkRepository.findById(scopeOfWorkID);
		if(scopeOfWork.isPresent()) {
			ScopeOfWork scopeOfWorkDetails = scopeOfWork.get();
			return new ScopeOfWorkDTO(scopeOfWorkDetails.getScopeOfWorkID(), scopeOfWorkDetails.getScopeOfWorkName(), scopeOfWorkDetails.getScopeOfWork());
		}
		throw new NoDataFoundException("Scope of Work not found with ID "+ scopeOfWorkID);
	}
}