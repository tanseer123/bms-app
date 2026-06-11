package com.bms.bmsapi.repository.model;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "motor_detail")
public class MotorDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer motorDetailId;

    @Column(name = "make")
    private String make;

    @Column(name = "serial_number")
    private String serialNumber;

    @Column(name = "frame_type")
    private String frameType;

    @Column(name = "insulation_class")
    private String insulationClass;
}
