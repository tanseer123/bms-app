package com.bms.bmsapi.repository.model;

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
@Table(name="quotation_particular_items")
public class QuotationParticularItems {

	@Id
	@Column(name="quotation_particular_items_id", nullable = false)
	//@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "quotation_particular_items_seq_generator")
	//@SequenceGenerator(name = "quotation_particular_items_seq_generator", sequenceName = "quotation_particular_items_seq", allocationSize=1)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer quotationParticularItemId;
	
	@Column(name="serial_number", nullable = false)
	private String serialNumber;
	
	@Column(name="particulars", nullable = false, columnDefinition = "LONGTEXT")
	@Lob
	private String particulars;
	
	@Column(name="uom", nullable = false)
	private String uom;
	
	@Column(name="quantity", nullable = false)
	private int quantity;
	
	@Column(name="rate")
	private Double rate;
	
	@Column(name="amount")
	private Double amount;
	
	@ManyToOne()
    @JoinColumn(name="quotation_particular_id")
	private QuotationParticulars quotationParticulars;
	
	@ManyToOne()
    @JoinColumn(name="quotation_particulars_group_id")
	private QuotationParticularGroups quotationParticularGroups;
}
