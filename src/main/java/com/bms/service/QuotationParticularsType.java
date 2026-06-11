package com.bms.service;

public enum QuotationParticularsType {

	ITEMS_ONLY("1"),
	GROUPS("2");
	
	private String type;
	private QuotationParticularsType(String type) {
		this.type = type;
	}
	public String getType() {
		return this.type;
	}
}