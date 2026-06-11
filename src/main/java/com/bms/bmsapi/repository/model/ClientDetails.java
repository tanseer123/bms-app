package com.bms.bmsapi.repository.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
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
@Table(name="client_details")
public class ClientDetails {

	@Id
	@Column(name="client_details_id", nullable = false)
	//@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "client_details_seq_generator")
	//@SequenceGenerator(name = "client_details_seq_generator", sequenceName = "client_details_seq", allocationSize=1)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer clientDetailsID;

	
	@Column(name="client_name", nullable = false)
	private String clientName;
	
	@Column(name="ref_no_prefix", nullable = false)
	private String refNoPrefix;
	
	@Column(name="contact_name", nullable = false)
	private String contactName;
	
	@Column(name="email")
	private String email;
	
	@Column(name="phone")
	private String phone;
		
	@Column(name="pr_number")
	private String prNumber;
		
	@Column(name="address")
	private String address;
	
	@Column(name="address_line2")
	private String addressLine2;
	
	@Column(name="address_line3")
	private String addressLine3;
	
}
