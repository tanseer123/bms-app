//package com.bms.service;
//
//import java.util.List;
//import com.bms.bmsapi.dto.BasicDetailsDTO;
//
//public interface BasicDetailsService {
//    List<BasicDetailsDTO> getAllBasicDetails();
//    void createBasicDetails(BasicDetailsDTO basicDetails);
//    void updateBasicDetails(BasicDetailsDTO basicDetails);
//}
package com.bms.service;

import com.bms.bmsapi.dto.BasicDetailsDTO;
import java.util.List;

public interface BasicDetailsService {
    List<BasicDetailsDTO> getAllBasicDetails();
    void createBasicDetails(BasicDetailsDTO basicDetails);
    void updateBasicDetails(BasicDetailsDTO basicDetails);
}
