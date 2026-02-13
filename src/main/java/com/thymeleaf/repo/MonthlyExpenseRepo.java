package com.thymeleaf.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;

import com.thymeleaf.entity.MasterSource;
import com.thymeleaf.entity.MonthlyExpenditure;

//public interface StockRepo extends CrudRepository<StockDetails, Integer> {

public interface MonthlyExpenseRepo extends JpaRepository<MonthlyExpenditure, Integer> {
	
	public Iterable<MonthlyExpenditure> findBySource(String name);
	
	@Query("select t from MonthlyExpenditure t where t.source=:source order by t.id desc")
	public List<MonthlyExpenditure> findLatestSource(@Param("source") String source);

	@Query("select t from MonthlyExpenditure t where t.id in (select max(t2.id) from MonthlyExpenditure t2 group by t2.source)")
	public List<MonthlyExpenditure> findSourceDetails();
}
