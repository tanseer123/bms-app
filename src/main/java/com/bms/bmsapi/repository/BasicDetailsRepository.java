//package com.bms.bmsapi.repository;
//
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.stereotype.Repository;
//
//import com.bms.bmsapi.repository.model.BasicDetails;
//
//@Repository
//public interface BasicDetailsRepository extends JpaRepository<BasicDetails, String> {
//
//}
package com.bms.bmsapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.bms.bmsapi.repository.model.BasicDetails;

@Repository
public interface BasicDetailsRepository extends JpaRepository<BasicDetails, Integer> {

}
