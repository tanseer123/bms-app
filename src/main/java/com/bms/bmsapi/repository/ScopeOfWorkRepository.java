package com.bms.bmsapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bms.bmsapi.repository.model.ScopeOfWork;

@Repository
public interface ScopeOfWorkRepository extends JpaRepository<ScopeOfWork, Integer> {

}
