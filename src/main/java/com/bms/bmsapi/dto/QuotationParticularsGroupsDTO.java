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
public class QuotationParticularsGroupsDTO {
	private Integer quotationParticularsGroupId;
	private String name;
	private Double total;
	private String totalLabel;
	private Double deductions;
	private Double discountPercent;
	private Double discountAmount;
	private String discountLabel;
	private Double grandTotal;
	private String grandTotalLabel;
	private List<QuotationParticularItemsDTO> quotationParticularItems;
	private List<QuotationParticularGroupTextDTO> quotationParticularGroupTexts;
}
