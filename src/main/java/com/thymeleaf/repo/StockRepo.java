package com.thymeleaf.repo;

import org.springframework.data.repository.PagingAndSortingRepository;

import com.thymeleaf.entity.StockDetails;

//public interface StockRepo extends CrudRepository<StockDetails, Integer> {

public interface StockRepo extends PagingAndSortingRepository<StockDetails, Integer> {
	
	public Iterable<StockDetails> findByItemName(String name);
	
}
