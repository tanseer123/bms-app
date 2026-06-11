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
@Table(name="quotation_particulars_group_text")
public class QuotationParticularGroupText {

	@Id
	@Column(name="quotation_particular_group_text_id", nullable = false)
	//@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "quotation_particulars_group_text_seq_generator")
	//@SequenceGenerator(name = "quotation_particulars_group_text_seq_generator", sequenceName = "quotation_particulars_group_text_seq", allocationSize=1)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer quotationParticularGroupTextId;

//	@Id
//	@GeneratedValue(strategy = GenerationType.TABLE, generator = "quotationParticularGroupTextGen")
//	@TableGenerator(
//			name = "quotationParticularGroupTextGen",
//			table = "quotation_particulars_group_text_seq",
//			pkColumnName = "seq_name",           // The column that holds the sequence name
//			valueColumnName = "next_val",          // The column that holds the next value
//			pkColumnValue = "quotation_particular_group_text", // A constant key for this sequence
//			allocationSize = 1
//	)
//	@Column(name="quotation_particular_group_text_id", nullable = false)

//@Id
//@GeneratedValue(strategy = GenerationType.IDENTITY)
//@Column(name="quotation_particular_group_text_id", nullable = false)
//private Integer quotationParticularGroupTextId;
////	private Integer quotationParticularGroupTextId;
	
	@Column(name="text", nullable = false)
	private String text;
		
	@ManyToOne()
    @JoinColumn(name="quotation_particulars_group_id")
	private QuotationParticularGroups quotationParticularGroups;
}
