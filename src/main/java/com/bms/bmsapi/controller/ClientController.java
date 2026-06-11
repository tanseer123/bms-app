package com.bms.bmsapi.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.bms.bmsapi.dto.ClientDTO;
import com.bms.service.ClientService;

@RestController
public class ClientController {

	@Autowired
	ClientService clientService;
	
	@GetMapping("/client/list")
	public List<ClientDTO> getClientList() {
		return clientService.getClients();
	}
	
	@PostMapping("/client")
	public void createClient(@RequestBody ClientDTO client) {
		clientService.createClient(client);
	}
	
	@PutMapping("/client")
	public void updateClient(@RequestBody ClientDTO clientD) {
		clientService.updateClient(clientD);
	}
}