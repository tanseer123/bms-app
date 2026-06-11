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
public class ReportResultsDTO {
	int page;
	int limit;
	int total;
	String column;
	String order;	
	List<ReportDTO> results;
}