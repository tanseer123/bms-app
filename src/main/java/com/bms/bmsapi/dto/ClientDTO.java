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
public class ClientDTO {

	int clientDetailsID; 
	String clientName;
	String refNoPrefix;
	String contactName;
	String email;
	String phone;
	String prNumber;
	String address;
	String addressLine2;
	String addressLine3;
	
	public void setAddress(String address) {
		this.address = address==null?"":address;
	}
	
	public void setAddressLine2(String address) {
		this.addressLine2 = address==null?"":address;
	}
	
	public void setAddressLine3(String address) {
		this.addressLine3 = address==null?"":address;
	}
}