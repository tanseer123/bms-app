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
public class QuotationParticularGroupTextDTO {	
	private Integer quotationParticularGroupTextId;
	private String text;
}
