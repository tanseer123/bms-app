package com.bms.bmsapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bms.bmsapi.repository.model.ClientDetails;

@Repository
public interface ClientRepository extends JpaRepository<ClientDetails, Integer> {

}
