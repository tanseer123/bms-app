package com.bms.service;

import static com.bms.bmsapi.repository.QuotationSpecification.*;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.bms.bmsapi.dto.ReportDTO;
import com.bms.bmsapi.dto.ReportResultsDTO;
import com.bms.bmsapi.repository.QuotationRepository;
import com.bms.bmsapi.repository.model.MotorDetails;
import com.bms.bmsapi.repository.model.Quotation;
import com.bms.bmsapi.repository.model.QuotationParticularItems;

@Service
public class ReportsServiceImpl implements ReportsService {

	SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");

	@Autowired
	private QuotationRepository quotationRepository;

	public ReportResultsDTO getResults(ReportDTO reportDTO, int page, int limit, String sortColumn,
			String sortDirection)  {
		if (reportDTO.getAllFields() != null && reportDTO.getAllFields().trim().length() <= 0) {
			reportDTO.setAllFields(null);
		}

		Pageable pageable = PageRequest.of(page, limit, Sort.by(Direction.valueOf(sortDirection), sortColumn));
		List<ReportDTO> reportsFinalList = new ArrayList<>();

		// Get filtered quotations with distinct results
		Page<Quotation> quotations = quotationRepository.findAll(
				getQuotationSpecification(reportDTO).and(distinctByRefNumber()),
				pageable
		);

		// Process each unique quotation
		for (Quotation quotation : quotations) {
			reportsFinalList.add(
					new ReportDTO(
							quotation.getQuotationID(),
							quotation.getRefNumber(),
							quotation.getCreatedDate(),
							quotation.getClientDetails().getClientName(),
							quotation.getClientEntity(),
							quotation.getClientDetails().getContactName(),
							quotation.getClientDetails().getEmail(),
							quotation.getClientDetails().getPhone(),
							quotation.getSubject(),
							quotation.getStatus(),
							quotation.getPoNumber(),
							quotation.getPoAmount(),
							quotation.getPoDate(),
							reportDTO.getAllFields()
					)
			);
		}
		// Create final results
		ReportResultsDTO results = new ReportResultsDTO();
		results.setResults(reportsFinalList);
		results.setColumn(sortColumn);
		results.setLimit(limit);
		results.setOrder(sortDirection);
		results.setPage(page);
		results.setTotal(reportsFinalList.size());
		return results;
	}
/*
		if(reportDTO.getAllFields()!=null&&reportDTO.getAllFields().trim().length()<=0) {
			reportDTO.setAllFields(null);
		}
		
		Pageable pageable = PageRequest.of(page, limit, Sort.by(Direction.valueOf(sortDirection), sortColumn));
        final List<ReportDTO> reportsFinalList = new LinkedList<ReportDTO>();
		byRefNumberLike(reportDTO.getAllFields());

		final Page<Quotation> quotations = quotationRepository.findAll(getQuotationSpecification(reportDTO), pageable);
       // tanseer duplciates change

		for(Quotation quotation:quotations){
			ReportDTO dto = new ReportDTO(quotation.getQuotationID(), quotation.getRefNumber(),
					quotation.getCreatedDate(), quotation.getClientDetails().getClientName(),
					quotation.getClientEntity(), quotation.getClientDetails().getContactName(),
					quotation.getClientDetails().getEmail(), quotation.getClientDetails().getPhone(),
					quotation.getSubject(), quotation.getStatus(), quotation.getPoNumber(), quotation.getPoAmount(),
					quotation.getPoDate(), reportDTO.getAllFields());
			reportsFinalList.add(dto);
			boolean isFirst = true;
			for(MotorDetails motor:quotation.getMotorDetails()) {
				try {
					ReportDTO dtoClone = dto;
					if(!isFirst) {
						dtoClone = (ReportDTO) dto.clone();
						reportsFinalList.add(dtoClone);
					}else
						isFirst = false;
					
					dtoClone.setVolts(motor.getVolts());
					dtoClone.setWattage(motor.getWattage());
					dtoClone.setRpm(motor.getRpm());
					
				} catch (CloneNotSupportedException e) {
					e.printStackTrace();
				}
			};

			isFirst = true;
			for(QuotationParticularItems particular: quotation.getQuotationParticulars().getQuotationParticularItems()){
				try {
					ReportDTO dtoClone = dto;
					if(!isFirst) {
						dtoClone = (ReportDTO) dto.clone();
						reportsFinalList.add(dtoClone);
					}else
						isFirst = false;					
					dtoClone.setAmount(particular.getAmount());
					dtoClone.setRate(particular.getRate());
					dtoClone.setQuantity(particular.getQuantity());
					
				} catch (CloneNotSupportedException e) {
					e.printStackTrace();
				}
			}
		};chec

		// if usimg old remove this
		//for (Quotation quotation : quotations) {
		//	ReportDTO dto = createBaseDTO(quotation, reportDTO.getAllFields());
		//	reportsFinalList.add(dto); // Only one row per quotation
		//}


		ReportResultsDTO results = new ReportResultsDTO();
		results.setResults(reportsFinalList);
		results.setColumn(sortColumn);
		results.setLimit(limit);
		results.setOrder(sortDirection);
		results.setPage(page);
		results.setTotal(reportsFinalList.size());
		return results;
	}

	private Specification<Quotation> getQuotationSpecification(ReportDTO reportDTO) {

		Specification<Quotation> quotationSpecification = null;

		if (reportDTO.getAllFields() != null) {
			quotationSpecification = byRefNumberLike(reportDTO.getAllFields())
					.or(byClientEntityLike(reportDTO.getAllFields())).or(bySubjectLike(reportDTO.getAllFields()))
					.or(byStatusLike(reportDTO.getAllFields())).or(byPONumberLike(reportDTO.getAllFields()))
					.or(byPOAmountEquals(reportDTO.getAllFields()))
					.or(byClientDetails(reportDTO.getAllFields(), reportDTO.getAllFields(), reportDTO.getAllFields(), reportDTO.getAllFields()))
					.or(byMotorDetais(reportDTO.getAllFields(), reportDTO.getAllFields(), reportDTO.getAllFields()))
					.or(byParticulars(reportDTO.getAllFields(), reportDTO.getAllFields(), reportDTO.getAllFields()));
		}

		if (reportDTO.getCreatedStartDate() != null || reportDTO.getCreatedEndDate() != null) {
			if (quotationSpecification == null) {
				quotationSpecification = byCreatedDateBetween(reportDTO.getCreatedStartDate(),
						reportDTO.getCreatedEndDate());
			} else {
				quotationSpecification
						.or(byCreatedDateBetween(reportDTO.getCreatedStartDate(), reportDTO.getCreatedEndDate()));
			}
		}

		return quotationSpecification;
	}
	*/

	//tanseer code for duplicate reports
	private ReportDTO createBaseDTO(Quotation quotation, String allFields) {
		return new ReportDTO(
				quotation.getQuotationID(),
				quotation.getRefNumber(),
				quotation.getCreatedDate(),
				quotation.getClientDetails().getClientName(),
				quotation.getClientEntity(),
				quotation.getClientDetails().getContactName(),
				quotation.getClientDetails().getEmail(),
				quotation.getClientDetails().getPhone(),
				quotation.getSubject(),
				quotation.getStatus(),
				quotation.getPoNumber(),
				quotation.getPoAmount(),
				quotation.getPoDate(),
				allFields
		);
	}

	//tanseer change duplicate
	private Specification<Quotation> getQuotationSpecification(ReportDTO reportDTO) {
		Specification<Quotation> specification = Specification.where(null);

		if (reportDTO.getAllFields() != null) {
			specification = specification.and(
					byRefNumberLike(reportDTO.getAllFields())
							.or(byClientEntityLike(reportDTO.getAllFields()))
							.or(bySubjectLike(reportDTO.getAllFields()))
							.or(byStatusLike(reportDTO.getAllFields()))
							.or(byPONumberLike(reportDTO.getAllFields()))
							.or(byPOAmountEquals(reportDTO.getAllFields()))
							.or(byClientDetails(
									reportDTO.getAllFields(),
									reportDTO.getAllFields(),
									reportDTO.getAllFields(),
									reportDTO.getAllFields()))
							.or(byMotorDetails(
									reportDTO.getAllFields(),
									reportDTO.getAllFields(),
									reportDTO.getAllFields()))
							.or(byParticulars(
									reportDTO.getAllFields(),
									reportDTO.getAllFields(),
									reportDTO.getAllFields()))
			);
		}

		if (reportDTO.getCreatedStartDate() != null || reportDTO.getCreatedEndDate() != null) {
			specification = specification.and(
					byCreatedDateBetween(reportDTO.getCreatedStartDate(), reportDTO.getCreatedEndDate())
			);
		}

		if (reportDTO.getPoStartDate() != null || reportDTO.getPoEndDate() != null) {
			specification = specification.and(
					byPODateBetween(reportDTO.getPoStartDate(), reportDTO.getPoEndDate())
			);
		}

		return specification;
	}

	private void populateMotorData(ReportDTO dto, MotorDetails motor) {
		dto.setVolts(motor.getVolts());
		dto.setWattage(motor.getWattage());
		dto.setRpm(motor.getRpm());
	}

	private void populateItemData(ReportDTO dto, QuotationParticularItems item) {
		dto.setQuantity(item.getQuantity());
		dto.setRate(item.getRate());
		dto.setAmount(item.getAmount());
	}


}