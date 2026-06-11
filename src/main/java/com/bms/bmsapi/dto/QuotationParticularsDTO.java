package com.bms.bmsapi.dto;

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
public class QuotationParticularsDTO {
	private Integer quotationParticularId;
	private Double total;
	private String totalLabel;
	private Double deductions;
	private String deductionsLabel;
	private Double discountPercent;
	private Double discountAmount;
	private String discountLabel;
	private Double grandTotal;
	private String grandTotalLabel;
	private List<QuotationParticularItemsDTO> quotationParticularItems;	
	private List<QuotationParticularsGroupsDTO> quotationParticularsGroups;
}
