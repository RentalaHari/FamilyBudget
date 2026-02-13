package com.thymeleaf.entity;



import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FilterData {

	private String sourceSelect;
	private String sortSelectItem;
	private String transactionFromDate;
	private String transactionToDate;
	private String loginUser;
}
