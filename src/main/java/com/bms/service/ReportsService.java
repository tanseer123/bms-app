package com.bms.service;

import com.bms.bmsapi.dto.ReportDTO;
import com.bms.bmsapi.dto.ReportResultsDTO;

public interface ReportsService {

	public ReportResultsDTO getResults(ReportDTO reportDTO, int pageNumber, int pageSize, String sortColumn, String sortDirection);
}
