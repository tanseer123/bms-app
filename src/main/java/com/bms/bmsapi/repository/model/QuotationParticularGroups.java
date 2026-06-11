package com.bms.bmsapi.repository.model;

import java.util.List;

import jakarta.persistence.*;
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
@Table(name="quotation_particulars_groups")
public class QuotationParticularGroups {

	@Id
	@Column(name="quotation_particulars_group_id", nullable = false)
	//@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "quotation_particulars_groups_seq_generator")
	//@SequenceGenerator(name = "quotation_particulars_groups_seq_generator", sequenceName = "quotation_particulars_groups_seq", allocationSize=1)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer quotationParticularsGroupId;
	
	@Column(name="name")
	@Lob
	private String name;
	
	@Column(name="total")
	private Double total;
	
	@Column(name="total_label")
	private String totalLabel;
	
	@Column(name="deductions")
	private Double deductions;
	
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
	
	@OneToMany(mappedBy="quotationParticularGroups", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<QuotationParticularItems> quotationParticularItems;
	
	@OneToMany(mappedBy="quotationParticularGroups", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<QuotationParticularGroupText> quotationParticularGroupTexts;
	
	@ManyToOne()
    @JoinColumn(name="quotation_particular_id")
	private QuotationParticulars quotationParticulars;	
}
