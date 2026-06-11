package com.bms.bmsapi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MotorDetailDTO {
    private Integer motorDetailId;
    private String make;
    private String serialNumber;
    private String frameType;
    private String insulationClass;
}
