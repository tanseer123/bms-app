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
public class QuotationScopeOfWorkDTO {	
	private Integer quotationScopeOfWorkId;
	private String quotationScopeOfWorkName;
	private String scopeOfWork;
}
