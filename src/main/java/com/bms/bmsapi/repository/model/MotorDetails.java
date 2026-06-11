package com.bms.bmsapi.repository.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name="motor_details")
public class MotorDetails {

	@Id
	@Column(name="motor_details_id", nullable = false)
	//@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "motor_details_seq_generator")
	//@SequenceGenerator(name = "motor_details_seq_generator", sequenceName = "motor_details_seq", allocationSize=1)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer motorDetailsID;
	
	@Column(name="motor_details_name", nullable = true)
	private String motorDetailsName;
	
	@Column(name="wattage", nullable = true)
	private String wattage;
	
	@Column(name="volts", nullable = true)
	private String volts;
	
	@Column(name="rpm", nullable = true)
	private String rpm;
	
	@Column(name="frame", nullable = true)
	private String frame;
	
	@Column(name="slno", nullable = true)
	private String slno;
	
	@Column(name="machine_number", nullable = true)
	private String machineNumber;
	
	@Column(name="hsn_code", nullable = true)
	private String hsnCode;
	
	@Column(name="make", nullable = true)
	private String make;
	@Column(name="additional_details", nullable = true)
	@Lob
	private String additionalDetails;
	
	@ManyToOne()
    @JoinColumn(name="quotation_id")
	private Quotation quotation;

	@Column(name = "rating", nullable = true)
	private String rating;


}
