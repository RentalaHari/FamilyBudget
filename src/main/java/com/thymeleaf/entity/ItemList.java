package com.thymeleaf.entity;

import java.util.List;

import javax.xml.bind.annotation.XmlRootElement;

import lombok.Data;

@Data
@XmlRootElement
public class ItemList {
	List<StockDetails> itemStockList;

}
