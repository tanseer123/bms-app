//package com.bms.bmsapi.dto;
//
//import lombok.*;
//
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//public class BasicDetailsDTO {
//
//    private String serviceReportNo;
//    private String ogpNo;
//    private String serviceReportDate;
//    private String ogpDate;
//}
package com.bms.bmsapi.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BasicDetailsDTO {
    private String serviceReportNo;
    private String ogpNo;
    private String serviceReportDate;
    private String ogpDate;
}
