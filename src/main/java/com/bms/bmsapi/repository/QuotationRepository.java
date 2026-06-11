package com.bms.bmsapi.repository;

import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bms.bmsapi.repository.model.Quotation;

@Repository
public interface QuotationRepository extends JpaRepository<Quotation, Integer>, JpaSpecificationExecutor<Quotation> {

	List<Quotation> findAllByOrderByCreatedDateDesc();
	
	List<Quotation> findByQuotationUniqueID(String quotationUniqueID);
	
	List<Quotation> findAll(Specification<Quotation> specification);
	
	@Query(value = "SELECT COALESCE(MAX(quotation_id), 0) + 1 FROM quotation", nativeQuery = true)
    Long getNextRefSeqValue();
	
	//@Query(value = "SELECT quotation_id, quotation_unique_id FROM quotation GROUP BY quotation_unique_id, created_date ORDER BY created_date DESC LIMIT 20", nativeQuery = true)
	//List<Object[]> getLatestQuotations();
	
	@Query(value = "SELECT MAX(revision), quotation_unique_id FROM quotation WHERE quotation_unique_id=:uniqueid GROUP BY quotation_unique_id, updated_date ORDER BY updated_date DESC", nativeQuery = true)
	List<Object[]> getLatestRevision(@Param("uniqueid")String refNumber);


	//	@Query(value = "SELECT MAX(quotation_id) AS quotation_id, quotation_unique_id, MAX(created_date) AS created_date " +
//			"FROM quotation " +
//			"GROUP BY quotation_unique_id " +
//			"ORDER BY MAX(created_date) DESC " +
//			"LIMIT 20", nativeQuery = true)
//	List<Object[]> getLatestQuotations();
@Query(value = "SELECT * FROM ( " +
		"   SELECT MAX(quotation_id) AS quotation_id, quotation_unique_id, MAX(created_date) AS created_date " +
		"   FROM quotation " +
		"   GROUP BY quotation_unique_id " +
		") t " +
		"ORDER BY t.created_date DESC " +
		"LIMIT 20",
		nativeQuery = true)
List<Object[]> getLatestQuotations();

}
