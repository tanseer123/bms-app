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
@Table(name="termsandconditions")
public class TermsAndConditions {

	@Id
	@Column(name="termsandconditions_id", nullable = false)
	//@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "termsandconditions_seq_generator")
	//@SequenceGenerator(name = "termsandconditions_seq_generator", sequenceName = "termsandconditions_seq", allocationSize=1)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer termsAndConditionsID;
	
	@Column(name="termsandconditions_name", nullable = false)
	private String termsAndConditionsName;

	@Lob
	@Column(name="termsandconditions", nullable = false, columnDefinition = "TEXT")
	private String termsAndConditions;	
	
}
