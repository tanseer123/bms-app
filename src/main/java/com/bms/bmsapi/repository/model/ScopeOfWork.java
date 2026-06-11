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
@Table(name="scopeofwork")
public class ScopeOfWork {

	@Id
	@Column(name="scope_of_work_id", nullable = false)
	//@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "scopeofwork_seq_generator")
	//@SequenceGenerator(name = "scopeofwork_seq_generator", sequenceName = "scopeofwork_seq", allocationSize=1)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer scopeOfWorkID;
	
	@Column(name="scope_of_work_name", nullable = false)
	private String scopeOfWorkName;

	@Lob
	@Column(name="scope_of_work", nullable = false,columnDefinition = "TEXT")
	private String scopeOfWork;	
	
}
