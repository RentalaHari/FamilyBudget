package com.thymeleaf.entity;



import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "daily_expense")
public class DailyExpense {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@NotNull(message = "Item Name can not be null!!")
    @NotEmpty(message = "Item Name can not be empty!!")
	private String itemName;
	private double itemPrice;
	private double subTotal;
	private String source;
	private String transactionType;
	
	private String transactionDate;
}
