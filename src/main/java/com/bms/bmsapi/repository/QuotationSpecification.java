package com.bms.bmsapi.repository;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

import com.bms.bmsapi.repository.model.ClientDetails;
import com.bms.bmsapi.repository.model.Quotation;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

public class QuotationSpecification {

	public static Specification<Quotation> byRefNumberLike(String refNumber) {
		return (root, query, builder) -> {
			return builder.like(root.get("refNumber"), StringUtils.isBlank(refNumber) ? likePattern("")
					: likePattern(refNumber));
		};
	}

	public static Specification<Quotation> byCreatedDateBetween(Date createdStartDate, Date createdEndDate) {
		return (root, query, builder) -> {
			return builder.between(root.get("createdDate"), createdStartDate,
					createdEndDate);
		};
	}

	public static Specification<Quotation> byClientEntityLike(String clientEntity) {
		return (root, query, builder) -> {
			return builder.like(root.get("clientEntity"),
					StringUtils.isBlank(clientEntity) ? likePattern("") : likePattern(clientEntity));
		};
	}
	
	public static Specification<Quotation> bySubjectLike(String subject) {
		return (root, query, builder) -> {
			return builder.like(root.get("subject"),
					StringUtils.isBlank(subject) ? likePattern("") : likePattern(subject));
		};
	}
	
	public static Specification<Quotation> byStatusLike(String status) {
		return (root, query, builder) -> {
			return builder.like(root.get("status"),
					StringUtils.isBlank(status) ? likePattern("") : likePattern(status));
		};
	}
	
	public static Specification<Quotation> byPONumberLike(String poNumber) {
		return (root, query, builder) -> {
			return builder.like(root.get("poNumber"),
					StringUtils.isBlank(poNumber) ? likePattern("") : likePattern(poNumber));
		};
	}
	
	public static Specification<Quotation> byPOAmountEquals(String poAmount) {
		return (root, query, builder) -> {
			return builder.like(root.get("poAmount"),
					StringUtils.isBlank(poAmount) ? likePattern("") : likePattern(poAmount));			
		};
	}
	
	public static Specification<Quotation> byPODateBetween(Date poStartDate, Date podEndDate) {
		return (root, query, builder) -> {
			return builder.between(root.get("poDate"), poStartDate,
					podEndDate);
		};
	}
		
	public static Specification<Quotation> byClientDetails(String clientName, String contactName, String email, String phone) {
		return (root, query, builder) -> {
			Join<ClientDetails, Quotation> client = root.join("clientDetails", JoinType.LEFT);
			Predicate clientNamePredicate = builder.like(client.get("clientName"),
					StringUtils.isBlank(clientName) ? likePattern("")
							: likePattern(clientName));
			Predicate contactNamePredicate = builder.like(client.get("contactName"),
					StringUtils.isBlank(contactName) ? likePattern("")
							: likePattern(contactName));
			Predicate emailPredicate = builder.like(client.get("email"),
					StringUtils.isBlank(email) ? likePattern("")
					: likePattern(email));
			Predicate phonePredicate = builder.like(client.get("phone"),
					StringUtils.isBlank(phone) ? likePattern("")
					: likePattern(phone));
			return builder.or(clientNamePredicate, contactNamePredicate, emailPredicate, phonePredicate);
		};
	}
	
	
	public static Specification<Quotation> byMotorDetails(String wattage, String volts, String rpm) {
		return (root, query, builder) -> {
			Join<ClientDetails, Quotation> motorDetails = root.join("motorDetails", JoinType.LEFT);
			Predicate wattagePredicate = builder.like(motorDetails.get("wattage"),
					StringUtils.isBlank(wattage) ? likePattern("")
							: likePattern(wattage));
			Predicate voltsPredicate = builder.like(motorDetails.get("volts"),
					StringUtils.isBlank(volts) ? likePattern("")
							: likePattern(volts));
			Predicate rpmPredicate = builder.like(motorDetails.get("rpm"),
					StringUtils.isBlank(rpm) ? likePattern("")
							: likePattern(rpm));
			return builder.or(wattagePredicate, voltsPredicate, rpmPredicate);
		};
	}

		
	public static Specification<Quotation> byParticulars(String quantity, String rate, String amount) {
		return (root, query, builder) -> {
			Join<ClientDetails, Quotation> quotationParticulars = root.join("quotationParticulars", JoinType.LEFT);
			Predicate predicate = null;			
			try {
				Predicate quantityPredicate = builder.equal(quotationParticulars.get("quantity"), Integer.valueOf(quantity));
				predicate = quantityPredicate;				
			}catch(Exception e) {}
			try {
				Predicate ratePredicate = builder.equal(quotationParticulars.get("rate"), Double.valueOf(rate));
				if(predicate!=null)
					builder.or(predicate, ratePredicate);
				else
					predicate = ratePredicate;
			}catch(Exception e) {}
			try {
				Predicate amountPredicate = builder.equal(quotationParticulars.get("amount"), Double.valueOf(amount));
				if(predicate!=null)
					builder.or(predicate, amountPredicate);
				else
					predicate = amountPredicate;
			}catch(Exception e) {}
			if(predicate==null)
				return builder.disjunction();
			return builder.or(predicate);
		};
	}
	// tanseer
	public static Specification<Quotation> distinctByRefNumber() {
		return (root, query, cb) -> {
			query.distinct(true);
			return null;
		};
	}
	
	private static String likePattern(String value) {
		return "%" + value + "%";
	}
}
