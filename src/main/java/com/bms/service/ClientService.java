package com.bms.service;

import java.util.List;

import com.bms.bmsapi.dto.ClientDTO;

public interface ClientService {

	public List<ClientDTO> getClients();
	
	public void updateClient(ClientDTO client);
	
	public void createClient(ClientDTO client);
	
	public ClientDTO getClient(Integer clientID) throws NoDataFoundException;
}
