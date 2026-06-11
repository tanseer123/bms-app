package com.bms.service;

public enum TypeOfOffer {
	QUOTATION("1", "QUOTATION"),  TECHNICAL_OFFER("2", "TECHNICAL OFFER"), BUDGETARY_OFFER("3", "BUDGETARY OFFER");

	String id;
	String offerName;

	private TypeOfOffer(String id, String offerName) {
		this.id = id;
		this.offerName = offerName;
	}

	public String getID() {
		return id;
	}
	
	public String getOfferName() {
		return offerName;
	}

	public static TypeOfOffer getTypeOfOffer(String id) {
		for (TypeOfOffer typeOfOffer : TypeOfOffer.values()) {
			if (typeOfOffer.getID().equalsIgnoreCase(id)) {
				return typeOfOffer;
			}
		}
		return TypeOfOffer.QUOTATION;
	}
}
