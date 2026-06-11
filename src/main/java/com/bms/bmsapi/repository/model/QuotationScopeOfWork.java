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
@Table(name="quotation_scopeofwork")
public class QuotationScopeOfWork {

	@Id
	@Column(name="quotation_scopeodwork_id", nullable = false)
	//@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "quotation_scopeofwork_seq_generator")
	//@SequenceGenerator(name = "quotation_scopeofwork_seq_generator", sequenceName = "quotation_scopeofwork_seq", allocationSize=1)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer quotationScopeOfWorkId;
	
	@Column(name="scope_of_work_name", nullable = false)
	private String scopeOfWorkName;

	@Lob
	@Column(name="scope_of_work", nullable = false,columnDefinition = "TEXT")
	private String scopeOfWork;
	
	@ManyToOne()
    @JoinColumn(name="quotation_id")
	private Quotation quotation;
}
