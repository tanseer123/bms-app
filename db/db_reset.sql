delete from quotation_particulars;
delete from quotation_scopeofwork;
delete from quotation_termsandconditions;
delete from quotation_client_details;
delete from motor_details;
delete from quotation;
delete from client_details;
delete from termsandconditions;
delete from scopeofwork;
update client_details_seq set next_val=1;
update quotation_client_details_seq set next_val=1;
update quotation_scopeofwork_seq set next_val=1;
update quotation_particulars_seq set next_val=1;
update quotation_termsandconditions_seq set next_val=1;
update motor_details_seq set next_val=1;
update quotation_seq set next_val=1;
update quotation_ref_seq set next_val=1;
update client_details_seq set next_val=1;
update termsandconditions_seq set next_val=1;
update scopeofwork_seq set next_val=1;


