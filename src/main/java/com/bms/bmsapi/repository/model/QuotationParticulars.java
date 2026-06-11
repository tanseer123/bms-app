package com.bms.bmsapi.repository.model;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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
@Table(name="quotation_particulars")
public class QuotationParticulars {

	@Id
	@Column(name="quotation_particular_id", nullable = false)
	//@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "quotation_particulars_seq_generator")
	//@SequenceGenerator(name = "quotation_particulars_seq_generator", sequenceName = "quotation_particulars_seq", allocationSize=1)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer quotationParticularId;
	
	@Column(name="total")
	private Double total;
	
	@Column(name="total_label")
	private String totalLabel;
	
	@Column(name="deductions")
	private Double deductions;
	
	@Column(name="deductions_label")
	private String deductionsLabel;
	
	@Column(name="discount_percent")
	private Double discountPercent;
	
	@Column(name="discount_amount")
	private Double discountAmount;
	
	@Column(name="discount_label")
	private String discountLabel;
	
	@Column(name="grand_total")
	private Double grandTotal;
	
	@Column(name="grand_total_label")
	private String grandTotalLabel;
	
	@OneToMany(mappedBy="quotationParticulars", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<QuotationParticularItems> quotationParticularItems;
	
	@OneToMany(mappedBy="quotationParticulars", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<QuotationParticularGroups> quotationParticularGroups;
	
	@ManyToOne()
    @JoinColumn(name="quotation_id")
	private Quotation quotation;	
}
