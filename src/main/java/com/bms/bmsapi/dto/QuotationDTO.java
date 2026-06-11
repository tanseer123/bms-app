package com.bms.bmsapi.dto;

import java.util.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuotationDTO {

	private Integer quotationID;
	private String quotationUniqueID;
	private String refNumber;
	private String quotationName;
	private Date createdDate;
	private String status;
	private String typeOfOffer;
	private String entity;
	private String subject;
	private String content;
	private String poNumber;
	private String poAmount;
	private Date poDate;
	private int revision;
	private Date updatedDate;
	private List<QuotationRevisionDTO> revisionList;
	private ClientDTO clientDetails;	
	private QuotationParticularsDTO quotationParticulars;
	private List<QuotationScopeOfWorkDTO> quotationScopeOfWorks;
	private List<QuotationTermsAndConditionsDTO> quotationTermsAndConditions;
	private List<MotorDetailsDTO> MotorDetails;
}
