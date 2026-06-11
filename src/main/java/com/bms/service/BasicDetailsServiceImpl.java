package com.bms.service;

import com.bms.bmsapi.dto.BasicDetailsDTO;
import com.bms.bmsapi.repository.BasicDetailsRepository;
import com.bms.bmsapi.repository.model.BasicDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BasicDetailsServiceImpl implements BasicDetailsService {

    @Autowired
    private BasicDetailsRepository basicDetailsRepository;

    @Override
    public List<BasicDetailsDTO> getAllBasicDetails() {
        List<BasicDetails> details = basicDetailsRepository.findAll();
        List<BasicDetailsDTO> result = new ArrayList<>();
        details.forEach(detail -> {
            result.add(new BasicDetailsDTO(detail.getServiceReportNo(), detail.getOgpNo(),
                    detail.getServiceReportDate(), detail.getOgpDate()));
        });
        return result;
    }

    @Override
    public void createBasicDetails(BasicDetailsDTO basicDetails) {
        BasicDetails entity = new BasicDetails(basicDetails.getServiceReportNo(),
                basicDetails.getOgpNo(), basicDetails.getServiceReportDate(), basicDetails.getOgpDate());
        basicDetailsRepository.save(entity);
    }

    @Override
    public void updateBasicDetails(BasicDetailsDTO basicDetails) {
        BasicDetails entity = new BasicDetails(basicDetails.getServiceReportNo(),
                basicDetails.getOgpNo(), basicDetails.getServiceReportDate(), basicDetails.getOgpDate());
        basicDetailsRepository.save(entity);
    }
}
