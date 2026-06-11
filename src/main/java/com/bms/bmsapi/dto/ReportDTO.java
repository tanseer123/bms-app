package com.bms.bmsapi.dto;

import java.util.Date;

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
public class ReportDTO implements Cloneable{ 

	private int quotationID;
	private String refNumber;
	private Date createdDate;
	private Date createdStartDate;
	private Date createdEndDate;
	private String clientName;
	private String entity;
	private String contactName;
	private String email;
	private String phone;
	private String wattage;
	private String volts;
	private String rpm;
	private String subject;
	private int quantity;
	private Double rate;
	private Double amount;
	private String status;
	private String poNumber;
	private String poAmount;
	private Date poDate;
	private Date poStartDate;
	private Date poEndDate;
	private String allFields;
	
	public ReportDTO(int quotationID, String refNumber, Date createdDate, String clientName, String entity, String contactName, String email, String phone, String subject, String status, String poNumber, String poAmount, Date poDate, String allFields){
		this.quotationID = quotationID;
		this.refNumber = refNumber;		
		this.createdDate = createdDate;
		this.clientName = clientName;
		this.entity = entity;
		this.contactName = contactName;
		this.email = email;
		this.phone = phone;
		this.subject = subject;
		this.status = status;
		this.poNumber = poNumber;
		this.poAmount = poAmount;
		this.poDate = poDate;
		this.allFields = allFields;
	}
	
	public Object clone()throws CloneNotSupportedException{  
		return super.clone();  
		}  
}
