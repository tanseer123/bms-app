package com.bms.service;

import java.sql.Date;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.UUID;
import java.util.GregorianCalendar;
import java.util.Calendar;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.bms.bmsapi.dto.ClientDTO;
import com.bms.bmsapi.dto.ExportDO;
import com.bms.bmsapi.dto.MotorDetailsDTO;
import com.bms.bmsapi.dto.QuotationDTO;
import com.bms.bmsapi.dto.QuotationParticularGroupTextDTO;
import com.bms.bmsapi.dto.QuotationParticularItemsDTO;
import com.bms.bmsapi.dto.QuotationParticularsDTO;
import com.bms.bmsapi.dto.QuotationParticularsGroupsDTO;
import com.bms.bmsapi.dto.QuotationRevisionDTO;
import com.bms.bmsapi.dto.QuotationScopeOfWorkDTO;
import com.bms.bmsapi.dto.QuotationTermsAndConditionsDTO;
import com.bms.bmsapi.repository.ClientRepository;
import com.bms.bmsapi.repository.QuotationRepository;
import com.bms.bmsapi.repository.model.MotorDetails;
import com.bms.bmsapi.repository.model.Quotation;
import com.bms.bmsapi.repository.model.QuotationClientDetails;
import com.bms.bmsapi.repository.model.QuotationParticularGroupText;
import com.bms.bmsapi.repository.model.QuotationParticularGroups;
import com.bms.bmsapi.repository.model.QuotationParticularItems;
import com.bms.bmsapi.repository.model.QuotationParticulars;
import com.bms.bmsapi.repository.model.QuotationScopeOfWork;
import com.bms.bmsapi.repository.model.QuotationTermsAndConditions;
import com.bms.service.export.ExportService;

@Service
public class QuotationServiceImpl implements QuotationService {

	@Autowired
	QuotationRepository quotationRepo;
	
	@Autowired
	ClientRepository clientRepo;
	
	@Autowired
	ClientService clientService;
	
	String refNumberFormat = "%s/%d/%d-%s";
	
	SimpleDateFormat dateFormat = new SimpleDateFormat("yy");
	
	@Autowired
	@Qualifier("itext_legacy_reports")
	ExportService exportService;
	
	@Autowired
	@Qualifier("excel_reports")
	ExportService excelExportService;
	
	public ExportDO exportQuotation(int quotationID, String type) throws NoDataFoundException, Exception{
		Optional<Quotation> optional = quotationRepo.findById(quotationID); 
		if(optional.isPresent()) {
			if(type!=null && type.equalsIgnoreCase("excel"))
				return excelExportService.export(optional.get());
			else
				return exportService.export(optional.get());	
		}else {
			throw new NoDataFoundException("Quotation Not Found");
		}		
	}
	
	
	public QuotationDTO getQuotation(Integer quotationID) throws NoDataFoundException{
		Optional<Quotation> optionalQuotationFromDB = quotationRepo.findById(quotationID);
		if(optionalQuotationFromDB.isPresent()) {
			Quotation quotationFromDB = optionalQuotationFromDB.get();
			
			List<Quotation> revisions = quotationRepo.findByQuotationUniqueID(quotationFromDB.getQuotationUniqueID());
			
			List<QuotationRevisionDTO> quotationRevisions = new ArrayList<QuotationRevisionDTO>();
			
			for(Quotation revision:revisions) {
				quotationRevisions.add(new QuotationRevisionDTO(revision.getRevision(), revision.getQuotationID(), revision.getUpdatedDate()));
			}
			
			com.bms.bmsapi.dto.QuotationDTO quotationDTO = new com.bms.bmsapi.dto.QuotationDTO(quotationFromDB.getQuotationID(),quotationFromDB.getQuotationUniqueID(),
					quotationFromDB.getRefNumber(), quotationFromDB.getQuotationName(), quotationFromDB.getCreatedDate(),
					quotationFromDB.getStatus(), quotationFromDB.getTypeOfOffer(), quotationFromDB.getClientEntity(), quotationFromDB.getSubject(), quotationFromDB.getContent(), quotationFromDB.getPoNumber(), quotationFromDB.getPoAmount(), quotationFromDB.getPoDate(), quotationFromDB.getRevision(), quotationFromDB.getUpdatedDate(), quotationRevisions , null, null, null, null, null);
			addClientDetailsForDTO(quotationFromDB, quotationDTO);
			addParticularsForDTO(quotationFromDB, quotationDTO);
			addScopeOfWorkForDTO(quotationFromDB, quotationDTO);
			addTermsAndConditionsForDTO(quotationFromDB, quotationDTO);
			addMotorDetailsForDTO(quotationFromDB, quotationDTO);
			return quotationDTO;
		}else {
			throw new NoDataFoundException("Quotation Not found");
		}
	}

	public List<com.bms.bmsapi.dto.QuotationDTO> getQuotations() {

		List<Object[]> quotationIDList = quotationRepo.getLatestQuotations();
		List<Integer> quotationIDs = quotationIDList.stream().map(objectArray->(Integer)objectArray[0]).toList();
		
		List<Quotation> quotationsFromDB = quotationRepo.findAllById(quotationIDs);
		quotationsFromDB = quotationsFromDB.stream().sorted((quotation1, quotation2)->quotation2.getQuotationID().compareTo(quotation1.getQuotationID())).collect(Collectors.toList());
		final List<com.bms.bmsapi.dto.QuotationDTO> quotationsToReturn = new ArrayList<com.bms.bmsapi.dto.QuotationDTO>(
				quotationsFromDB.size());
		quotationsFromDB.forEach(quotation -> {
			com.bms.bmsapi.dto.QuotationDTO quotationDTO = new com.bms.bmsapi.dto.QuotationDTO(
					quotation.getQuotationID(), quotation.getQuotationUniqueID() ,quotation.getRefNumber(), quotation.getQuotationName(),
					quotation.getCreatedDate(), quotation.getStatus(), quotation.getTypeOfOffer(), quotation.getClientEntity(), quotation.getSubject(), quotation.getContent(),null, null,
					null,0, null, null, null, null, null, null, null);
			quotationsToReturn.add(quotationDTO);
		});

		return quotationsToReturn;
	}

	public QuotationDTO addClientDetailsForDTO(Quotation quotation, QuotationDTO quotationDTO) {
		QuotationClientDetails clientDetails = quotation.getClientDetails();
		ClientDTO clientDTO = new ClientDTO(clientDetails.getClientDetailsID(), clientDetails.getClientName(), null,
				clientDetails.getContactName(), clientDetails.getEmail(), clientDetails.getPhone(), clientDetails.getPrNumber(),
				clientDetails.getAddress(), clientDetails.getAddressLine2(), clientDetails.getAddressLine3());
		quotationDTO.setClientDetails(clientDTO);
		return quotationDTO;
	}

	public Quotation addClientDetailsForDO(Quotation quotation, QuotationDTO quotationDTO, boolean isNewQuotation) {
//		ClientDetails clientDetails = clientService.getClient(quotationDTO.getClientDetails().getClientDetailsID());
		ClientDTO clientDTO = quotationDTO.getClientDetails();
//		if(isNewQuotation) {
			QuotationClientDetails clientDetails = new QuotationClientDetails(null, clientDTO.getClientName(),
					clientDTO.getContactName(), clientDTO.getEmail(), clientDTO.getPhone(), clientDTO.getPrNumber(), clientDTO.getAddress(), clientDTO.getAddressLine2(), clientDTO.getAddressLine3(), quotation);
			quotation.setClientDetails(clientDetails);
//		}else {
//			QuotationClientDetails clientDetails = new QuotationClientDetails(clientDTO.getClientDetailsID(), clientDTO.getClientName(),
//					clientDTO.getContactName(), clientDTO.getEmail(), clientDTO.getPhone(), clientDTO.getPrNumber(), clientDTO.getAddress(), clientDTO.getAddressLine2(), clientDTO.getAddressLine3(), quotation);
//			quotation.setClientDetails(clientDetails);
//		}
		
		return quotation;
	}

	public QuotationDTO addParticularsForDTO(Quotation quotation, QuotationDTO quotationDTO) {
		QuotationParticulars quotationParticularsDO = quotation.getQuotationParticulars();
		QuotationParticularsDTO quotationParticularsDTO = new QuotationParticularsDTO(quotationParticularsDO.getQuotationParticularId(), quotationParticularsDO.getTotal(), quotationParticularsDO.getTotalLabel(), quotationParticularsDO.getDeductions(), quotationParticularsDO.getDeductionsLabel(), quotationParticularsDO.getDiscountPercent(), quotationParticularsDO.getDiscountAmount(), quotationParticularsDO.getDiscountLabel(), quotationParticularsDO.getGrandTotal(), quotationParticularsDO.getGrandTotalLabel() , null, null);
		quotationDTO.setQuotationParticulars(quotationParticularsDTO);
		
		if(quotation.getQuotationParticulars().getQuotationParticularItems()!=null && quotation.getQuotationParticulars().getQuotationParticularItems().size()>0) {
			List<QuotationParticularItemsDTO> particularItems = quotation.getQuotationParticulars().getQuotationParticularItems().stream()
					.map(particularDO -> new QuotationParticularItemsDTO(particularDO.getQuotationParticularItemId(),
							particularDO.getSerialNumber(), particularDO.getParticulars(), particularDO.getUom(),
							particularDO.getQuantity(), particularDO.getRate(), particularDO.getAmount()))
					.collect(Collectors.toList());
			quotationDTO.getQuotationParticulars().setQuotationParticularItems(particularItems);
		} 
		if(quotation.getQuotationParticulars().getQuotationParticularGroups()!=null && quotation.getQuotationParticulars().getQuotationParticularGroups().size()>0) {			
			List<QuotationParticularsGroupsDTO> quotationParticularGroupsDTOs = new ArrayList<QuotationParticularsGroupsDTO>();
			for(QuotationParticularGroups quotationParticularsGroupsDO:quotationParticularsDO.getQuotationParticularGroups()) {
				QuotationParticularsGroupsDTO quotationParticularGroupsDTO = new QuotationParticularsGroupsDTO(quotationParticularsGroupsDO.getQuotationParticularsGroupId(), quotationParticularsGroupsDO.getName(), quotationParticularsGroupsDO.getTotal(), quotationParticularsGroupsDO.getTotalLabel(), quotationParticularsGroupsDO.getDeductions(), quotationParticularsGroupsDO.getDiscountPercent(), quotationParticularsGroupsDO.getDiscountAmount(), quotationParticularsGroupsDO.getDiscountLabel(), quotationParticularsGroupsDO.getGrandTotal(), quotationParticularsGroupsDO.getGrandTotalLabel() , null, null);
				
				List<QuotationParticularItemsDTO> particulars = quotationParticularsGroupsDO.getQuotationParticularItems().stream()
						.map(particularDO -> new QuotationParticularItemsDTO(particularDO.getQuotationParticularItemId(),
								particularDO.getSerialNumber(), particularDO.getParticulars(), particularDO.getUom(),
								particularDO.getQuantity(), particularDO.getRate(), particularDO.getAmount()))
						.collect(Collectors.toList());
				quotationParticularGroupsDTO.setQuotationParticularItems(particulars);
				List<QuotationParticularGroupTextDTO> groupTextDTOs = quotationParticularsGroupsDO.getQuotationParticularGroupTexts().stream()
						.map(groupText->new QuotationParticularGroupTextDTO(groupText.getQuotationParticularGroupTextId(), groupText.getText()))
						.collect(Collectors.toList());
				quotationParticularGroupsDTO.setQuotationParticularGroupTexts(groupTextDTOs);
				quotationParticularGroupsDTOs.add(quotationParticularGroupsDTO);
			}
			quotationParticularsDTO.setQuotationParticularsGroups(quotationParticularGroupsDTOs);			
		}
		return quotationDTO;
	}

	public Quotation addParticularsForDO(Quotation quotation, QuotationDTO quotationDTO) {
		if (quotationDTO.getQuotationParticulars() == null) {
			return quotation;
		}
		
		QuotationParticularsDTO quotationParticularsDTO = quotationDTO.getQuotationParticulars();
		QuotationParticulars quotationParticularsDO = new QuotationParticulars(quotationParticularsDTO.getQuotationParticularId(), quotationParticularsDTO.getTotal(), quotationParticularsDTO.getTotalLabel() , quotationParticularsDTO.getDeductions(), quotationParticularsDTO.getDeductionsLabel(),quotationParticularsDTO.getDiscountPercent(), quotationParticularsDTO.getDiscountAmount(), quotationParticularsDTO.getDiscountLabel(), quotationParticularsDTO.getGrandTotal(), quotationParticularsDTO.getGrandTotalLabel(), null, null, quotation);
		quotation.setQuotationParticulars(quotationParticularsDO);
		
		if(quotationDTO.getQuotationParticulars().getQuotationParticularItems()!=null && quotationDTO.getQuotationParticulars().getQuotationParticularItems().size()>0) {			
			List<QuotationParticularItems> particulars = quotationDTO.getQuotationParticulars().getQuotationParticularItems().stream()
					.map(particularDTO -> new QuotationParticularItems(particularDTO.getQuotationParticularItemId(),
							particularDTO.getSerialNumber(), particularDTO.getParticulars(), particularDTO.getUom(),
							particularDTO.getQuantity(), particularDTO.getRate(), particularDTO.getAmount(), quotation.getQuotationParticulars(), null))
					.collect(Collectors.toList());
			quotation.getQuotationParticulars().setQuotationParticularItems(particulars);
		} 
		if(quotationDTO.getQuotationParticulars().getQuotationParticularsGroups()!=null && quotationDTO.getQuotationParticulars().getQuotationParticularsGroups().size()>0) {			
			List<QuotationParticularGroups> quotationParticularGroupsDOs = new ArrayList<QuotationParticularGroups>();
			for(QuotationParticularsGroupsDTO quotationParticularsGroupsDTO:quotationParticularsDTO.getQuotationParticularsGroups()) {
				QuotationParticularGroups quotationParticularGroupsDO = new QuotationParticularGroups(null, quotationParticularsGroupsDTO.getName(), quotationParticularsGroupsDTO.getTotal(), quotationParticularsGroupsDTO.getTotalLabel(), quotationParticularsGroupsDTO.getDeductions(), quotationParticularsGroupsDTO.getDiscountPercent(), quotationParticularsGroupsDTO.getDiscountAmount(), quotationParticularsGroupsDTO.getDiscountLabel(), quotationParticularsGroupsDTO.getGrandTotal(), quotationParticularsGroupsDTO.getGrandTotalLabel() , null, null, quotationParticularsDO);
				
				List<QuotationParticularItems> particulars = quotationParticularsGroupsDTO.getQuotationParticularItems().stream()
						.map(particularDTO -> new QuotationParticularItems(particularDTO.getQuotationParticularItemId(),
								particularDTO.getSerialNumber(), particularDTO.getParticulars(), particularDTO.getUom(),
								particularDTO.getQuantity(), particularDTO.getRate(), particularDTO.getAmount(), null, quotationParticularGroupsDO))
						.collect(Collectors.toList());
				quotationParticularGroupsDO.setQuotationParticularItems(particulars);
				
				List<QuotationParticularGroupText> groupTextDO = quotationParticularsGroupsDTO.getQuotationParticularGroupTexts().stream()
						.map(groupText->new QuotationParticularGroupText(groupText.getQuotationParticularGroupTextId(), groupText.getText(), quotationParticularGroupsDO))
						.collect(Collectors.toList());
				quotationParticularGroupsDO.setQuotationParticularGroupTexts(groupTextDO);
				quotationParticularGroupsDOs.add(quotationParticularGroupsDO);
			}
			quotationParticularsDO.setQuotationParticularGroups(quotationParticularGroupsDOs);			
		}
		return quotation;
	}

	public QuotationDTO addScopeOfWorkForDTO(Quotation quotation, QuotationDTO quotationDTO) {
		List<QuotationScopeOfWorkDTO> scopeOfWorkDTO = quotation.getQuotationScopeOfWork().stream()
				.map(scopeOfWork -> new QuotationScopeOfWorkDTO(scopeOfWork.getQuotationScopeOfWorkId(), scopeOfWork.getScopeOfWorkName(), 
						scopeOfWork.getScopeOfWork()))
				.collect(Collectors.toList());
		quotationDTO.setQuotationScopeOfWorks(scopeOfWorkDTO);
		return quotationDTO;
	}

	public Quotation addScopeOfWorkDO(Quotation quotation, QuotationDTO quotationDTO) {
		List<QuotationScopeOfWork> scopeOfWork = quotationDTO.getQuotationScopeOfWorks().stream()
				.map(scopeOfWorkDTO -> new QuotationScopeOfWork(scopeOfWorkDTO.getQuotationScopeOfWorkId(), scopeOfWorkDTO.getQuotationScopeOfWorkName(), 
						scopeOfWorkDTO.getScopeOfWork(), quotation))
				.collect(Collectors.toList());
		quotation.setQuotationScopeOfWork(scopeOfWork);
		return quotation;
	}

	public QuotationDTO addTermsAndConditionsForDTO(Quotation quotation, QuotationDTO quotationDTO) {
		List<QuotationTermsAndConditionsDTO> termsAndConditionsDTO = quotation.getQuotationTermsAndConditions().stream()
				.map(termsAndConditions -> new QuotationTermsAndConditionsDTO(
						termsAndConditions.getAuotationTermsAndConditionsId(),
						termsAndConditions.getTermsAndConditions()))
				.collect(Collectors.toList());
		quotationDTO.setQuotationTermsAndConditions(termsAndConditionsDTO);
		return quotationDTO;
	}

	public QuotationDTO addTermsAndConditionsDO(Quotation quotation, QuotationDTO quotationDTO) {
		List<QuotationTermsAndConditions> termsAndConditions = quotationDTO.getQuotationTermsAndConditions().stream()
				.map(termsAndConditionsDTO -> new QuotationTermsAndConditions(
						termsAndConditionsDTO.getQuotationTermsAndConditionsID(),
						termsAndConditionsDTO.getTermsAndConditions(), quotation))
				.collect(Collectors.toList());
		quotation.setQuotationTermsAndConditions(termsAndConditions);
		return quotationDTO;
	}
	
	public QuotationDTO addMotorDetailsForDTO(Quotation quotation, QuotationDTO quotationDTO) {
		List<MotorDetailsDTO> motorDetailsDTO = quotation.getMotorDetails().stream()
				.map(motorDetails -> new MotorDetailsDTO(
						motorDetails.getMotorDetailsID(),
						motorDetails.getMotorDetailsName(),
						motorDetails.getWattage(),
						motorDetails.getVolts(),
						motorDetails.getRpm(),
						motorDetails.getFrame(),
						motorDetails.getSlno(),
						motorDetails.getMachineNumber(),
						motorDetails.getHsnCode(),
						motorDetails.getMake(),
						motorDetails.getAdditionalDetails(),
						motorDetails.getRating()))
				.collect(Collectors.toList());
		quotationDTO.setMotorDetails(motorDetailsDTO);
		return quotationDTO;
	}
	
	public QuotationDTO addMotorDetailsDO(Quotation quotation, QuotationDTO quotationDTO) {
		List<MotorDetails> motorDetails = quotationDTO.getMotorDetails().stream()
				.map(motorDetailsDTO -> new MotorDetails(
						motorDetailsDTO.getMotorDetailsID(),
						motorDetailsDTO.getMotorDetailsName(),
						motorDetailsDTO.getWattage(),
						motorDetailsDTO.getVolts(),
						motorDetailsDTO.getRpm(),
						motorDetailsDTO.getFrame(),
						motorDetailsDTO.getSlno(),
						motorDetailsDTO.getMachineNumber(),
						motorDetailsDTO.getHsnCode(),
						motorDetailsDTO.getMake(),
						motorDetailsDTO.getAdditionalDetails(),
						quotation,
						motorDetailsDTO.getRating()))
				//tanseer change
				.collect(Collectors.toList());
		quotation.setMotorDetails(motorDetails);
		return quotationDTO;
	}

	public QuotationDTO createQuotation(QuotationDTO quotationDTO) throws BMSServiceException{
		java.sql.Date poDate = quotationDTO.getPoDate()==null?null:new Date(quotationDTO.getPoDate().getTime());
		Quotation quotation = new Quotation(quotationDTO.getQuotationID(), null, quotationDTO.getQuotationName(),
				new Date(quotationDTO.getCreatedDate().getTime()), quotationDTO.getStatus(),
				quotationDTO.getRefNumber(), quotationDTO.getTypeOfOffer(), quotationDTO.getEntity(), quotationDTO.getSubject(), quotationDTO.getContent(), quotationDTO.getPoNumber(), quotationDTO.getPoAmount(), poDate, 1, new Timestamp(new java.util.Date().getTime()), null, null, null, null, null);
		
		quotation.setQuotationUniqueID(UUID.randomUUID().toString());
		
		// Generate reference number using MySQL's auto-increment
		Long nextSeqRefValue = quotationRepo.getNextRefSeqValue();
		GregorianCalendar calender = new GregorianCalendar();
		int presentYear = calender.get(Calendar.YEAR);
		calender.roll(Calendar.YEAR, true);			

		//String refNumber = String.format(refNumberFormat, quotationDTO.getClientDetails().getClientName(), nextSeqRefValue, presentYear, dateFormat.format(calender.getTime()));

		//quotation.setRefNumber(refNumber);
		if (quotationDTO.getRefNumber() == null || quotationDTO.getRefNumber().isBlank()) {
			String refNumber = String.format(refNumberFormat, quotationDTO.getClientDetails().getClientName(), nextSeqRefValue, presentYear, dateFormat.format(calender.getTime()));
			quotation.setRefNumber(refNumber);
		} else {
			quotation.setRefNumber(quotationDTO.getRefNumber());
		}


		addClientDetailsForDO(quotation, quotationDTO, true);
		
		// Handle QuotationParticulars
		if(quotationDTO.getQuotationParticulars() != null) {
			if(quotationDTO.getQuotationParticulars().getQuotationParticularItems() != null) {
				quotationDTO.getQuotationParticulars().getQuotationParticularItems().stream()
					.forEach(particular -> particular.setQuotationParticularItemId(null));
			}
			if(quotationDTO.getQuotationParticulars().getQuotationParticularsGroups() != null) {
				for(QuotationParticularsGroupsDTO group: quotationDTO.getQuotationParticulars().getQuotationParticularsGroups()) {
					group.setQuotationParticularsGroupId(null);
					if(group.getQuotationParticularGroupTexts() != null) {
						group.getQuotationParticularGroupTexts().stream()
							.forEach(particular -> particular.setQuotationParticularGroupTextId(null));
					}
					if(group.getQuotationParticularItems() != null) {
						group.getQuotationParticularItems().stream()
							.forEach(particular -> particular.setQuotationParticularItemId(null));
					}
				}			
			}
		}
		addParticularsForDO(quotation, quotationDTO);
		
		// Handle QuotationScopeOfWork
		if(quotationDTO.getQuotationScopeOfWorks() != null) {
			quotationDTO.getQuotationScopeOfWorks().stream()
				.forEach(particular -> particular.setQuotationScopeOfWorkId(null));
			addScopeOfWorkDO(quotation, quotationDTO);
		}
		
		// Handle QuotationTermsAndConditions
		if(quotationDTO.getQuotationTermsAndConditions() != null) {
			quotationDTO.getQuotationTermsAndConditions().stream()
				.forEach(particular -> particular.setQuotationTermsAndConditionsID(null));
			addTermsAndConditionsDO(quotation, quotationDTO);
		}
		
		// Handle MotorDetails
		if(quotationDTO.getMotorDetails() != null) {
			quotationDTO.getMotorDetails().stream()
				.forEach(particular -> particular.setMotorDetailsID(null));
			addMotorDetailsDO(quotation, quotationDTO);
		}
		
		try {
			Quotation savedQuotation = quotationRepo.save(quotation);
			return getQuotation(savedQuotation.getQuotationID());
		}catch(Exception e) {
			throw new BMSServiceException(e.getMessage());
		}
	}

	public QuotationDTO updateQuotation(QuotationDTO quotationDTO)  throws BMSServiceException,NoDataFoundException{
		
		Optional<Quotation> existingQuotationOption = quotationRepo.findById(quotationDTO.getQuotationID());
		if(!existingQuotationOption.isPresent()) {
			throw new NoDataFoundException("Quotaion with ID "+quotationDTO.getQuotationID()+" not found");
		}
		List<Object[]> objects = quotationRepo.getLatestRevision(quotationDTO.getQuotationUniqueID());
		
		quotationDTO.setRevision(existingQuotationOption.get().getRevision());
		quotationDTO.setQuotationID(null);
		java.sql.Date poDate = quotationDTO.getPoDate()==null?null:new Date(quotationDTO.getPoDate().getTime());
		
		Quotation quotation = new Quotation(quotationDTO.getQuotationID(), quotationDTO.getQuotationUniqueID(), quotationDTO.getQuotationName(),
				new Date(quotationDTO.getCreatedDate().getTime()), quotationDTO.getStatus(),
				quotationDTO.getRefNumber(), quotationDTO.getTypeOfOffer(), quotationDTO.getEntity(), quotationDTO.getSubject(), quotationDTO.getContent(), quotationDTO.getPoNumber(), quotationDTO.getPoAmount(), poDate, ((int)objects.get(0)[0])+1, new Timestamp(new java.util.Date().getTime()), null, null, null, null, null);
		addClientDetailsForDO(quotation, quotationDTO, false);
		
		//We are setting the PK as null, so that it saves as a new quotation, with a different revision.
		if(quotationDTO.getQuotationParticulars().getQuotationParticularItems()!=null) {
			quotationDTO.getQuotationParticulars().getQuotationParticularItems().stream().forEach(particular->particular.setQuotationParticularItemId(null));	
		}
		if(quotationDTO.getQuotationParticulars()!=null) {
			quotationDTO.getQuotationParticulars().setQuotationParticularId(null);
			for(QuotationParticularsGroupsDTO groupDTO: quotationDTO.getQuotationParticulars().getQuotationParticularsGroups()) {
				groupDTO.setQuotationParticularsGroupId(null);
				groupDTO.getQuotationParticularItems().stream().forEach(item->item.setQuotationParticularItemId(null));
				groupDTO.getQuotationParticularGroupTexts().stream().forEach(text->text.setQuotationParticularGroupTextId(null));
			}
		}		
		addParticularsForDO(quotation, quotationDTO);
		
		quotationDTO.getQuotationScopeOfWorks().stream().forEach(particular->particular.setQuotationScopeOfWorkId(null));
		addScopeOfWorkDO(quotation, quotationDTO);
		quotationDTO.getQuotationTermsAndConditions().stream().forEach(particular->particular.setQuotationTermsAndConditionsID(null));
		addTermsAndConditionsDO(quotation, quotationDTO);
		quotationDTO.getMotorDetails().stream().forEach(particular->particular.setMotorDetailsID(null));
		addMotorDetailsDO(quotation, quotationDTO);
		quotation.setQuotationID(null);;
		
		
		try {
			Quotation savedQuotation = quotationRepo.save(quotation);
			return getQuotation(savedQuotation.getQuotationID());
		}catch(Exception e) {
			throw new BMSServiceException(e.getMessage());
		}
	}
}