package com.bms.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bms.bmsapi.dto.ClientDTO;
import com.bms.bmsapi.repository.ClientRepository;
import com.bms.bmsapi.repository.model.ClientDetails;

@Service
public class ClientServiceImpl implements ClientService{

	@Autowired
	private ClientRepository clientRepository;
	
	@Override
	public List<ClientDTO> getClients(){
		List<ClientDetails> clientDetails = clientRepository.findAll();
		List<ClientDTO> clients = new ArrayList<ClientDTO>(clientDetails.size());
		clientDetails.forEach(client->{
			clients.add(new ClientDTO(client.getClientDetailsID(), client.getClientName(), client.getRefNoPrefix() ,client.getContactName(), client.getEmail(), client.getPhone(), client.getPrNumber() , client.getAddress(), client.getAddressLine2(), client.getAddressLine3()));
		});
		
		return clients;
	}
	
	@Override
	public void updateClient(ClientDTO client) {
		ClientDetails clientDetails = new ClientDetails(client.getClientDetailsID(), client.getClientName(), client.getRefNoPrefix() ,client.getContactName(), client.getEmail(), client.getPhone(), client.getPrNumber(), client.getAddress(), client.getAddressLine2(), client.getAddressLine3());
		clientRepository.save(clientDetails);
	}
	
	@Override
	public void createClient(ClientDTO client) {
		ClientDetails clientDetails = new ClientDetails(null, client.getClientName(), client.getRefNoPrefix(), client.getContactName(), client.getEmail(), client.getPhone(), client.getPrNumber() ,client.getAddress(), client.getAddressLine2(), client.getAddressLine3());
		clientRepository.save(clientDetails);
	}
	
	@Override
	public ClientDTO getClient(Integer clientID) throws NoDataFoundException{
		Optional<ClientDetails> clientDetails = clientRepository.findById(clientID);
		if(clientDetails.isPresent()) {
			ClientDetails client = clientDetails.get(); 
			return new ClientDTO(client.getClientDetailsID(), client.getClientName(), client.getRefNoPrefix(), client.getContactName(), client.getEmail(), client.getPhone(), client.getPrNumber(), client.getAddress(), client.getAddressLine2(), client.getAddressLine3());
		}
			 
		throw new NoDataFoundException("Client Details not found with ID "+ clientID);
	}
}