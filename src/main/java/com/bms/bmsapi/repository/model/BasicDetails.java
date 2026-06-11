//package com.bms.bmsapi.repository.model;
//
//import jakarta.persistence.*;
//import lombok.*;
//import java.time.LocalDate;
//
////
//@Data
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//@Entity
//@Table(name = "basic_details")
//public class BasicDetails {
//
//    @Id
//    @Column(name = "service_report_no", nullable = false)
//    private String serviceReportNo;
//
//    @Column(name = "ogp_no", nullable = false)
//    private String ogpNo;
//
//    @Column(name = "service_report_date", nullable = false)
//    private String serviceReportDate;
//
//    @Column(name = "ogp_date", nullable = false)
//    private String ogpDate;
//}
//package com.bms.bmsapi.repository.model;
//
//import jakarta.persistence.*;
//import lombok.*;

package com.bms.bmsapi.repository.model;

import jakarta.persistence.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "basic_details")
public class BasicDetails {

    @Id
    @Column(name = "service_report_no")
    private String serviceReportNo;

    @Column(name = "ogp_no")
    private String ogpNo;

    @Column(name = "service_report_date")
    private String serviceReportDate;

    @Column(name = "ogp_date")
    private String ogpDate;
}
