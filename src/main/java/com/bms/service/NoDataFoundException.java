package com.bms.service;

public class NoDataFoundException extends Exception{
	
	private static final long serialVersionUID = -4421565049110729893L;

	public NoDataFoundException(String message) {		
		super(message);
	}
}
