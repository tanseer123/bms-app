//package com.bms.bmsapi.controller;
//
//import java.util.List;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.*;
//
//import com.bms.bmsapi.dto.BasicDetailsDTO;
//import com.bms.service.BasicDetailsService;
//
//@RestController
//@RequestMapping("/basic-details")
//public class BasicDetailsController {
//
//    @Autowired
//    private BasicDetailsService basicDetailsService;
//
//    @GetMapping("/list")
//    public List<BasicDetailsDTO> getAllBasicDetails() {
//        return basicDetailsService.getAllBasicDetails();
//    }
//
//    @PostMapping
//    public void createBasicDetails(@RequestBody BasicDetailsDTO basicDetails) {
//        basicDetailsService.createBasicDetails(basicDetails);
//    }
//
//    @PutMapping
//    public void updateBasicDetails(@RequestBody BasicDetailsDTO basicDetails) {
//        basicDetailsService.updateBasicDetails(basicDetails);
//    }
//}
package com.bms.bmsapi.controller;

import com.bms.bmsapi.dto.BasicDetailsDTO;
import com.bms.service.BasicDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/basic-details")
public class BasicDetailsController {

    @Autowired
    private BasicDetailsService basicDetailsService;

    @GetMapping("/list")
    public List<BasicDetailsDTO> getAllBasicDetails() {
        return basicDetailsService.getAllBasicDetails();
    }

    @PostMapping
    public void createBasicDetails(@RequestBody BasicDetailsDTO basicDetails) {
        basicDetailsService.createBasicDetails(basicDetails);
    }

    @PutMapping
    public void updateBasicDetails(@RequestBody BasicDetailsDTO basicDetails) {
        basicDetailsService.updateBasicDetails(basicDetails); } }
