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
public class MotorDetailsDTO {
	
	private Integer motorDetailsID;	
	private String motorDetailsName;	
	private String wattage;
	private String volts;
	private String rpm;
	private String frame;
	private String slno;
	private String machineNumber;
	private String hsnCode;
	private String make;
	private String additionalDetails;
	private String rating;



}
