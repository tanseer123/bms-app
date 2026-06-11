package com.bms.bmsapi.repository.model;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name="quotation")
public class Quotation {

	@Id
	@Column(name="quotation_id", nullable = false)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer quotationID;
	
	@Column(name="quotation_unique_id", nullable = false)
	private String quotationUniqueID;
	
	@Column(name="quotation_name", nullable = false)
	private String quotationName;
	
	@Column(name="created_date", nullable = false)
	private Date createdDate;
	
	@Column(name="status", nullable = false)
	private String status;
	
	@Column(name="ref_number", nullable = false)
	private String refNumber;
	
	@Column(name="type_of_offer", nullable = false)
	private String typeOfOffer;
	
	@Column(name="client_entity", nullable = false)
	private String clientEntity;
	
	@Column(name="subject", nullable = false)
	private String subject;
	
	@Column(name="content", nullable = false)
	private String content;
		
	@Column(name="po_number")
	private String poNumber;
	
	@Column(name="po_amount")
	private String poAmount;
	
	@Column(name="po_date")
	private Date poDate;
	
	@Column(name="revision")
	private Integer revision;
	
	@Column(name="updated_date")
	private Timestamp updatedDate;
		
	@OneToOne(mappedBy="quotation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)    
	private QuotationClientDetails clientDetails;
	
	@OneToOne(mappedBy="quotation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)    
	private QuotationParticulars quotationParticulars;
	
	@OneToMany(mappedBy="quotation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<QuotationScopeOfWork> quotationScopeOfWork;
	
	@OneToMany(mappedBy="quotation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<QuotationTermsAndConditions> quotationTermsAndConditions;
	
	@OneToMany(mappedBy="quotation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<MotorDetails> motorDetails;
}
