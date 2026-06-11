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
@Table(name="quotation_termsandconditions")
public class QuotationTermsAndConditions {

	@Id
	@Column(name="quotation_termsandconditions_id", nullable = false)
	//@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "quotation_termsandconditions_seq_generator")
	//@SequenceGenerator(name = "quotation_termsandconditions_seq_generator", sequenceName = "quotation_termsandconditions_seq", allocationSize=1)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer auotationTermsAndConditionsId;

	@Lob
	@Column(name="termsandconditions", nullable = false,columnDefinition = "TEXT")
	private String termsAndConditions;
	
	@ManyToOne()
    @JoinColumn(name="quotation_id")
	private Quotation quotation;
}
