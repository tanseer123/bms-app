--masterdb--
CREATE LOGIN bmsproduser WITH PASSWORD = 'b!m@s#A!p@i#'
GO
---Prod---
CREATE SCHEMA bmsprod
CREATE USER bmsproduser
	FOR LOGIN bmsproduser
	WITH DEFAULT_SCHEMA = bmsprod
GO
GRANT SELECT,UPDATE,INSERT,DELETE ON SCHEMA::bmsprod TO bmsproduser;

CREATE TABLE bmsprod.client_details (
  client_details_id int NOT NULL,
  client_name varchar(100) DEFAULT NULL,
  ref_no_prefix varchar(100) DEFAULT NULL,
  contact_name varchar(100) DEFAULT NULL,
  email varchar(100) DEFAULT NULL,
  phone varchar(100) DEFAULT NULL,
  pr_number varchar(100) DEFAULT NULL,
  address varchar(100) DEFAULT NULL,
  address_line2 varchar(100) DEFAULT NULL,
  address_line3 varchar(100) DEFAULT NULL,
  PRIMARY KEY (client_details_id)  
);

CREATE SEQUENCE bmsprod.client_details_seq  
    START WITH 1  
    INCREMENT BY 1 ;  
GO

CREATE TABLE bmsstage.quotation (
  quotation_id int NOT NULL,
  quotation_unique_id varchar(50) DEFAULT NULL,
  quotation_name varchar(100) DEFAULT NULL,
  created_date date DEFAULT NULL,
  updated_date datetime DEFAULT NULL,
  status varchar(100) DEFAULT NULL,
  ref_number varchar(100) DEFAULT NULL,
  type_of_offer varchar(100) DEFAULT NULL,
  client_entity varchar(100) DEFAULT NULL,
  subject varchar(1000) DEFAULT NULL,
  content varchar(1000) DEFAULT NULL,
  po_number varchar(100) DEFAULT NULL,
  po_amount varchar(100) DEFAULT NULL,
  po_date date DEFAULT NULL,
  revision int NOT NULL,  
  PRIMARY KEY (quotation_id)
);

CREATE SEQUENCE bmsprod.quotation_seq  
    START WITH 1  
    INCREMENT BY 1 ;  
GO

CREATE TABLE bmsprod.quotation_client_details (
  client_details_id int NOT NULL,
  client_name varchar(100) DEFAULT NULL,
  contact_name varchar(100) DEFAULT NULL,
  email varchar(100) DEFAULT NULL,
  phone varchar(100) DEFAULT NULL,
  pr_number varchar(100) DEFAULT NULL,
  address varchar(100) DEFAULT NULL,
  address_line2 varchar(100) DEFAULT NULL,
  address_line3 varchar(100) DEFAULT NULL,
  quotation_id INT NULL,
  PRIMARY KEY (client_details_id),  
  CONSTRAINT quotation_client_details_FK FOREIGN KEY (quotation_id) REFERENCES bmsstage.quotation(quotation_id)
);

CREATE SEQUENCE bmsprod.quotation_client_details_seq  
    START WITH 1  
    INCREMENT BY 1 ;  
GO

CREATE SEQUENCE bmsprod.quotation_ref_seq  
    START WITH 1  
    INCREMENT BY 1 ;  
GO


CREATE TABLE bmsprod.quotation_particulars (
	quotation_particular_id INT NOT NULL,	
	total float(12) NULL,
	total_label varchar(100) NULL,	
	deductions float(12) NULL,
	deductions_label varchar(100) NULL
	discount_percent float(12) NULL,
	discount_amount float(12) NULL,
	discount_label varchar(100) NULL
	grand_total float(12) NULL,
	grand_total_label varchar(100) NULL
	quotation_id INT NULL,
	CONSTRAINT quotation_particulars_pk PRIMARY KEY (quotation_particular_id),
	CONSTRAINT quotation_particulars_FK FOREIGN KEY (quotation_id) REFERENCES bmsprod.quotation(quotation_id)
);

CREATE SEQUENCE bmsprod.quotation_particulars_seq  
    START WITH 1  
    INCREMENT BY 1 ;  
GO

CREATE TABLE bmsprod.quotation_particulars_groups (
	quotation_particulars_group_id INT NOT NULL,
	name varchar(100) NULL,
	total float(12) NULL,
	deductions float(12) NULL,
	discount_percent float(12) NULL,
	discount_amount float(12) NULL,
	grand_total float(12) NULL,
	quotation_particular_id INT NULL,
	CONSTRAINT quotation_particulars_group_pk PRIMARY KEY (quotation_particulars_group_id),
	CONSTRAINT quotation_particulars_group_FK FOREIGN KEY (quotation_particular_id) REFERENCES bmsprod.quotation_particulars(quotation_particular_id)
);

CREATE SEQUENCE bmsprod.quotation_particulars_groups_seq  
    START WITH 1  
    INCREMENT BY 1 ;  
GO

CREATE TABLE bmsprod.quotation_particulars_group_text (
	quotation_particulars_group_text_id INT NOT NULL,
	text varchar(500) NULL,	
	quotation_particulars_group_id INT NULL,
	CONSTRAINT quotation_particular_group_text_pk PRIMARY KEY (quotation_particulars_group_text_id),
	CONSTRAINT quotation_particular_group_text_FK FOREIGN KEY (quotation_particulars_group_id) REFERENCES bmsprod.quotation_particulars_groups(quotation_particulars_group_id)
);

CREATE SEQUENCE bmsprod.quotation_particulars_group_text_seq  
    START WITH 1  
    INCREMENT BY 1 ;  
GO

CREATE TABLE bmsprod.quotation_particular_items (
	quotation_particular_items_id INT NOT NULL,
	serial_number varchar(100) NULL,
	particulars varchar(1000) NULL,
	uom varchar(100) NULL,
	quantity INT NULL,
	rate float(12) NULL,
	amount float(12) NULL,
	quotation_particular_id INT NULL,
	quotation_particulars_group_id INT NULL,
	CONSTRAINT quotation_particulars_items_pk PRIMARY KEY (quotation_particular_items_id),	
	CONSTRAINT quotation_particular_items_quotation_particulars_FK FOREIGN KEY (quotation_particular_id) REFERENCES bmsprod.quotation_particulars(quotation_particular_id),
	CONSTRAINT quotation_particular_items_group_FK FOREIGN KEY (quotation_particulars_group_id) REFERENCES bmsprod.quotation_particulars_groups(quotation_particulars_group_id)
);

CREATE SEQUENCE bmsprod.quotation_particular_items_seq  
    START WITH 1  
    INCREMENT BY 1 ;  
GO

CREATE TABLE bmsprod.quotation_scopeofwork (
	quotation_scopeodwork_id INT NOT NULL,
	scope_of_work_name  nvarchar(200),
	scope_of_work  nvarchar(4000),
	quotation_id INT NULL,
	CONSTRAINT quotation_scopeofwork_pk PRIMARY KEY (quotation_scopeodwork_id),
	CONSTRAINT quotation_scopeofwork_FK FOREIGN KEY (quotation_id) REFERENCES bmsprod.quotation(quotation_id)
);

CREATE SEQUENCE bmsprod.quotation_scopeofwork_seq  
    START WITH 1  
    INCREMENT BY 1 ;  
GO

CREATE TABLE bmsprod.quotation_termsandconditions (
	quotation_termsandconditions_id INT NOT NULL,
	termsandconditions  nvarchar(4000),
	quotation_id INT NULL,
	CONSTRAINT quotation_termsandconditions_pk PRIMARY KEY (quotation_termsandconditions_id),
	CONSTRAINT quotation_termsandconditions_FK FOREIGN KEY (quotation_id) REFERENCES bmsprod.quotation(quotation_id)
);

CREATE SEQUENCE bmsprod.quotation_termsandconditions_seq  
    START WITH 1  
    INCREMENT BY 1 ;  
GO

CREATE TABLE bmsprod.motor_details (
	motor_details_id INT NOT NULL,
	motor_details_name varchar(1000) NULL,
	wattage varchar(100) NULL,
	volts varchar(100) NULL,
	rpm varchar(100) NULL,
	frame varchar(100) NULL,
	slno varchar(100) NULL,
	machine_number varchar(100) NULL,
	hsn_code varchar(100) NULL,
	make varchar(100) NULL,
	quotation_id INT NULL,
	CONSTRAINT motor_details_pk PRIMARY KEY (motor_details_id),
	CONSTRAINT motor_details_FK FOREIGN KEY (quotation_id) REFERENCES bmsprod.quotation(quotation_id)
);

CREATE SEQUENCE bmsprod.motor_details_seq  
    START WITH 1  
    INCREMENT BY 1 ;  
GO

CREATE TABLE bmsprod.scopeofwork (
	scope_of_work_id INT NOT NULL,
	scope_of_work_name varchar(1000) NULL,
	scope_of_work  nvarchar(4000),	
	CONSTRAINT scopeofwork_pk PRIMARY KEY (scope_of_work_id)
);

CREATE SEQUENCE bmsprod.scopeofwork_seq  
    START WITH 1  
    INCREMENT BY 1 ;  
GO

CREATE TABLE bmsprod.termsandconditions (
	termsandconditions_id INT NOT NULL,
	termsandconditions_name varchar(1000) NULL,
	termsandconditions  nvarchar(4000),
	CONSTRAINT termsandconditions_pk PRIMARY KEY (termsandconditions_id)	
);

CREATE SEQUENCE bmsprod.termsandconditions_seq  
    START WITH 1  
    INCREMENT BY 1 ;  
GO

--drop tables--
drop table bmsprod.termsandconditions;
drop table bmsprod.scopeofwork;
drop table bmsprod.motor_details;
drop table bmsprod.quotation_termsandconditions;
drop table bmsprod.quotation_scopeofwork;
drop table bmsprod.quotation_particulars;
drop table bmsprod.quotation;
drop table bmsprod.client_details;

drop sequence bmsprod.client_details_seq;
drop sequence bmsprod.termsandconditions_seq;
drop sequence bmsprod.scopeofwork_seq;
drop sequence bmsprod.motor_details_seq;
drop sequence bmsprod.quotation_termsandconditions_seq;
drop sequence bmsprod.quotation_particulars_seq;
drop sequence bmsprod.quotation_seq;