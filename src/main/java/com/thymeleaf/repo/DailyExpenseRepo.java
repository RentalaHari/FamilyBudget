package com.thymeleaf.repo;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.thymeleaf.entity.DailyExpense;


public interface DailyExpenseRepo extends JpaRepository<DailyExpense, Integer> {

	public Iterable<DailyExpense> findByItemName(String itemName);

	@Query("SELECT t FROM DailyExpense t ORDER BY t.id DESC")
	public List<DailyExpense> findAllOrderByIdDesc();
	
	@Query("select t from DailyExpense t where t.transactionDate > :fromDate and t.transactionDate < :toDate order by t.id desc")
	public List<DailyExpense> findDataByDateRange(@Param("fromDate") Date fromDate, @Param("toDate") Date toDate);
	
	@Query("SELECT t FROM DailyExpense t ORDER BY :selectItem DESC")
	public List<DailyExpense> findSortedDataBySelectedItem(@Param("selectItem") String selectItem);
	
	@Query("SELECT t FROM DailyExpense t where t.source=:sourceItem ORDER BY t.id DESC")
	public List<DailyExpense> findFilteredDataBySourceItem(@Param("sourceItem") String sourceItem);
	
	@Query("SELECT t FROM DailyExpense t where t.id = (select max(d.id) from DailyExpense d where d.source=:sourceItem)")
	public DailyExpense getLatestBySource(@Param("sourceItem") String sourceItem);
	
	//              SELECT EXTRACT(YEAR FROM transaction_date) AS transactionDate, EXTRACT(MONTH FROM transaction_date) AS transactionType, item_name, sum(item_price) FROM Daily_Expense WHERE item_name in ('Chase-CC', 'BOA-CC','Mortage','JEA', 'HOA', 'Internet', 'Gas') GROUP BY item_name, transactionDate, transactionType ORDER BY transactionDate, transactionType desc;
//	@Query(value = "SELECT EXTRACT(YEAR FROM transaction_date) AS transactionDate, EXTRACT(MONTH FROM transaction_date) AS transactionType, item_name, item_price FROM Daily_Expense WHERE item_name in ('Chase-CC', 'BOA-CC','Mortage','JEA', 'HOA', 'Internet', 'Gas') ORDER BY transactionDate, transactionType desc", nativeQuery = true)
	@Query(value = "SELECT EXTRACT(YEAR FROM transaction_date) AS transactionDate, EXTRACT(MONTH FROM transaction_date) AS transactionType, item_name, sum(item_price) FROM Daily_Expense WHERE item_name in ('Chase-CC', 'BOA-CC','Mortgage','JEA', 'HOA', 'Internet', 'Gas') GROUP BY item_name, transactionDate, transactionType ORDER BY transactionDate, transactionType desc, item_Name asc", nativeQuery = true)
	//@Query(value = "SELECT transactionDate, transactionType, itemName, itemPrice FROM DailyExpense WHERE itemName in ('Chase-CC', 'BOA-CC','Mortage','JEA', 'HOA', 'PVK', 'Internet') ORDER BY transactionDate, transactionType desc", nativeQuery = true)
	public List<Object[]> getAllExpenseByMonth();
	
	
}
