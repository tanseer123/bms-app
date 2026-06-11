package com.bms.bmsapi.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bms.bmsapi.dto.ReportDTO;
import com.bms.bmsapi.dto.ReportResultsDTO;
import com.bms.service.ReportsService;

@RestController
public class ReportsController {

	@Autowired
	ReportsService reportsService;
	
	@PostMapping("/reports/list")
	public ReportResultsDTO getFilterQuotationList(@RequestBody ReportDTO reportsDTO, @RequestParam(value="page",defaultValue  = "0", required=false) int page, @RequestParam(value="limit",defaultValue  = "100", required=false) int limit, @RequestParam(value="column",defaultValue  = "quotationID", required=false) String column, @RequestParam(value="order",defaultValue  = "DESC", required=false) String order) {
		return reportsService.getResults(reportsDTO, page, limit, column, order);
	}
}
