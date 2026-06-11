package com.bms.bmsapi.dto;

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
public class QuotationParticularItemsDTO {	
	private Integer quotationParticularItemId;
	private String serialNumber;
	private String particulars;
	private String uom;
	private int quantity;
	private Double rate;
	private Double amount;	
}
