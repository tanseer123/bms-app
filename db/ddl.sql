CREATE DATABASE `bms` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

CREATE TABLE `client_details` (
  `client_details_id` int NOT NULL AUTO_INCREMENT,
  `client_name` varchar(100) DEFAULT NULL,
  `contact_name` varchar(100) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `phone` varchar(100) DEFAULT NULL,
  `pr_number` varchar(100) DEFAULT NULL,
  `address` varchar(100) DEFAULT NULL,
  `address_line2` varchar(100) DEFAULT NULL,
  `address_line3` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`client_details_id`)  
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `client_details_seq` (
  `next_val` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE `quotation` (
  `quotation_id` int NOT NULL AUTO_INCREMENT,
  `quotation_name` varchar(100) DEFAULT NULL,
  `created_date` date DEFAULT NULL,
  `updated_date` timestamp DEFAULT NULL,
  `status` varchar(100) DEFAULT NULL,
  `ref_number` varchar(100) DEFAULT NULL,
  `type_of_offer` varchar(100) DEFAULT NULL,
  `client_entity` varchar(100) DEFAULT NULL,
  `subject` varchar(1000) DEFAULT NULL,
  `content` varchar(100) DEFAULT NULL,
  `po_number` varchar(100) DEFAULT NULL,
  `po_amount` varchar(100) DEFAULT NULL,
  `po_date` date DEFAULT NULL,
  `revision` int NOT NULL,
  `client_details_id` int DEFAULT NULL,
  PRIMARY KEY (`quotation_id`),  
  KEY `quotation_FK` (`client_details_id`),
  CONSTRAINT `quotation_FK` FOREIGN KEY (`client_details_id`) REFERENCES `client_details` (`client_details_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `quotation_seq` (
  `next_val` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1;



CREATE TABLE quotation_particulars (
	quotation_particular_id INT NOT NULL AUTO_INCREMENT,
	serial_number varchar(100) NULL,
	particulars varchar(1000) NULL,
	uom varchar(100) NULL,
	quantity INT NULL,
	rate DOUBLE NULL,
	amount DOUBLE NULL,
	quotation_id INT NULL,
	CONSTRAINT quotation_particulars_pk PRIMARY KEY (quotation_particular_id),
	CONSTRAINT quotation_particulars_FK FOREIGN KEY (quotation_id) REFERENCES quotation(quotation_id)
)
ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `quotation_particulars_seq` (
  `next_val` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE quotation_scopeofwork (
	quotation_scopeodwork_id INT NOT NULL AUTO_INCREMENT,
	scope_of_work_name  text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci,
	scope_of_work  text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci,
	quotation_id INT NULL,
	CONSTRAINT quotation_scopeofwork_pk PRIMARY KEY (quotation_scopeodwork_id),
	CONSTRAINT quotation_scopeofwork_FK FOREIGN KEY (quotation_id) REFERENCES quotation(quotation_id)
)
ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `quotation_scopeofwork_seq` (
  `next_val` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE quotation_termsandconditions (
	quotation_termsandconditions_id INT NOT NULL AUTO_INCREMENT,
	termsandconditions  text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci,
	quotation_id INT NULL,
	CONSTRAINT quotation_termsandconditions_pk PRIMARY KEY (quotation_termsandconditions_id),
	CONSTRAINT quotation_termsandconditions_FK FOREIGN KEY (quotation_id) REFERENCES quotation(quotation_id)
)
ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `quotation_termsandconditions_seq` (
  `next_val` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE motor_details (
	motor_details_id INT NOT NULL AUTO_INCREMENT,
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
	CONSTRAINT motor_details_FK FOREIGN KEY (quotation_id) REFERENCES quotation(quotation_id)
)
ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `motor_details_seq` (
  `next_val` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE scopeofwork (
	scope_of_work_id INT NOT NULL AUTO_INCREMENT,
	scope_of_work_name varchar(1000) NULL,
	scope_of_work  text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci,	
	CONSTRAINT scopeofwork_pk PRIMARY KEY (scope_of_work_id)
)
ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `scopeofwork_seq` (
  `next_val` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE termsandconditions (
	termsandconditions_id INT NOT NULL AUTO_INCREMENT,
	termsandconditions_name varchar(1000) NULL,
	termsandconditions  text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci,
	CONSTRAINT termsandconditions_pk PRIMARY KEY (termsandconditions_id)	
)
ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `termsandconditions_seq` (
  `next_val` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

insert into  motor_details_seq values (1);
insert into  quotation_termsandconditions_seq values (1);
insert into  quotation_scopeofwork_seq values (1);
insert into  termsandconditions_seq values (1);
insert into  scopeofwork_seq values (1);
insert into  quotation_particulars_seq values (1);
insert into  client_details_seq values (1);
insert into  quotation_seq values (1);
