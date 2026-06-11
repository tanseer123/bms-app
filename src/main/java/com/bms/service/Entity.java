package com.bms.service;

public enum Entity {

	VIKAS_ELECTRICALS("1","Vikas Electrical Works"),
	VIKAS_PIONEERS("2","Vikas Pioneers India Pvt Ltd");
	
	private String id;
	private String fullName;
	
	private Entity(String id, String fullName) {
		this.id = id;
		this.fullName = fullName;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}
	
	public static Entity getEntity(String id) {
		for(Entity entity:Entity.values()) {
			if(entity.getId().equalsIgnoreCase(id)) 
				return entity;
		}
		return null;
	}
		
}