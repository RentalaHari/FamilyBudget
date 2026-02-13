package com.thymeleaf.controllers;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;

import org.aspectj.lang.annotation.After;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.thymeleaf.entity.DailyExpense;
import com.thymeleaf.entity.FilterData;
import com.thymeleaf.entity.MasterSource;
import com.thymeleaf.entity.MonthlyExpenditure;
import com.thymeleaf.entity.StockDetails;
import com.thymeleaf.services.DailyExpenseService;
import com.thymeleaf.services.MasterSourceService;
import com.thymeleaf.services.MonthlyExpenseService;
import com.thymeleaf.services.PaginationService;
import com.thymeleaf.services.StockService;

@Controller
@RequestMapping(path = "/")
public class BudgetController {

	@Autowired
	private StockService stockService;

	@Autowired
	PaginationService paginationService;

	@Autowired
	private DailyExpenseService dailyExpenseService;

	@Autowired
	private MonthlyExpenseService monthlyExpenseService;

	@Autowired
	private MasterSourceService masterSourceService;

	@After(value = "@annotation(operationContext)", argNames = "operationContext")
	public void afterExecution() {

	}

	@RequestMapping(path = "/resultExpenseItems", method = RequestMethod.GET)
	public String stockResultScreen(Model model) {
		Page<StockDetails> page = stockService.findAll();

		long totalElements = page.getTotalElements();
		int totalPages = page.getTotalPages();
		model.addAttribute("stockDetails", new StockDetails());
		model.addAttribute("stockResult", page.getContent());
		model.addAttribute("totalElements", totalElements);
		model.addAttribute("totalPages", totalPages);

		return "stockData";
	}

	@RequestMapping(path = "/addExpenseItemScreen", method = RequestMethod.GET)
	public String addExpenseItemScreen(Model model, @RequestParam("loginUser") String loginUser) {
		model.addAttribute("masterSource", masterSourceService.findAll().filter(s -> s.getStatus().equals("A")));
		model.addAttribute("loginUser", loginUser);
		model.addAttribute("dailyExpenseDetails", new DailyExpense());
		/*
		 * Page<MasterSource> findAll = masterSourceService.findAll();
		 * model.addAttribute("masterSource", findAll);
		 */

		return "addExpense";
	}

	@RequestMapping(path = "/addExpenseItemSave", method = RequestMethod.POST)
	public String addNewItemSave(Model model, @Valid DailyExpense dailyExpense, Errors error) {
		model.addAttribute("masterSource", masterSourceService.getActiveSource());
		if(model.getAttribute("masterSource") == null) {
			model.addAttribute("masterSource", masterSourceService.findAll().filter(s -> s.getStatus().equals("A")));
		}
		model.addAttribute("dailyExpenseDetails", new DailyExpense());

		DailyExpense latestBySource = dailyExpenseService.getLatestBySource(dailyExpense.getSource());
		//List<MasterSource> activeSource = masterSourceService.getActiveSource();
		if (latestBySource != null && !dailyExpense.getItemName().isBlank() && !dailyExpense.getSource().isBlank()
				&& dailyExpense.getItemPrice() > 0) {
			if (dailyExpense.getTransactionDate().isEmpty()) {
				dailyExpense.setTransactionDate(paginationService.getSystemDateTime());
			}
			if (dailyExpense.getTransactionType().equals("CR")) {
				dailyExpense.setItemPrice(-dailyExpense.getItemPrice());
			}
			if (!dailyExpense.getSource().equals("BOA-CA")) {
				dailyExpense.setSubTotal(latestBySource.getSubTotal() + dailyExpense.getItemPrice());
			} else {
				dailyExpense.setSubTotal(latestBySource.getSubTotal() - dailyExpense.getItemPrice());
			}
			dailyExpenseService.save(dailyExpense);

			MonthlyExpenditure latestSource = monthlyExpenseService.getLatestSource(dailyExpense);

			monthlyExpenseService.save(latestSource);
			if (!dailyExpense.getItemName().equals("BOA-CA")) {
				
				MonthlyExpenditure me2 = new MonthlyExpenditure();
				DailyExpense de = new DailyExpense();
				de.setItemName("Card Payment");
				de.setItemPrice(dailyExpense.getItemPrice());
				//de.setSubTotal(0.0);
				de.setTransactionType(dailyExpense.getTransactionType());
				de.setTransactionDate(dailyExpense.getTransactionDate());
				
				if (dailyExpense.getSource().equals("BOA-CA") && dailyExpense.getItemName().equals("BOA-CC")) {
					DailyExpense sourceExpense = dailyExpenseService.getLatestBySource("BOA-CC");
					me2.setAvailable(6000.00);
					me2.setSource("BOA-CC");
					me2.setExpense(dailyExpense.getItemPrice());
					me2.setTotalAmt(0);
					me2.setTransactionDate(paginationService.getSystemDateTime());
					de.setSource("BOA-CC");
					de.setSubTotal(sourceExpense.getSubTotal() - dailyExpense.getItemPrice());
					monthlyExpenseService.save(me2);
					dailyExpenseService.save(de);
				} else if (dailyExpense.getSource().equals("BOA-CA") && dailyExpense.getItemName().equals("Chase-CC")) {
					DailyExpense sourceExpense = dailyExpenseService.getLatestBySource("Chase-CC");
					me2.setAvailable(8500.00);
					me2.setSource("Chase-CC");
					me2.setExpense(dailyExpense.getItemPrice());
					me2.setTotalAmt(0);
					me2.setTransactionDate(paginationService.getSystemDateTime());
					monthlyExpenseService.save(me2);
					de.setSource("Chase-CC");
					de.setSubTotal(sourceExpense.getSubTotal() - dailyExpense.getItemPrice());
					dailyExpenseService.save(de);
	
				} else if (dailyExpense.getSource().equals("BOA-CA") && dailyExpense.getItemName().equals("CITI-CC")) {
					DailyExpense sourceExpense = dailyExpenseService.getLatestBySource("CITI-CC");
					me2.setAvailable(8100.00);
					me2.setSource("CITI-CC");
					me2.setExpense(dailyExpense.getItemPrice());
					me2.setTotalAmt(0);
					me2.setTransactionDate(paginationService.getSystemDateTime());
					monthlyExpenseService.save(me2);
					de.setSource("CITI-CC");
					de.setSubTotal(sourceExpense.getSubTotal() - dailyExpense.getItemPrice());
					dailyExpenseService.save(de);
	
				}
			}
			model.addAttribute("message", "Success");
		} else if(latestBySource == null) {
			dailyExpenseService.save(dailyExpense);
			MonthlyExpenditure oneTimeData = new MonthlyExpenditure();
			oneTimeData.setSource(dailyExpense.getSource());
			oneTimeData.setExpense(dailyExpense.getItemPrice());
			oneTimeData.setTotalAmt(dailyExpense.getItemPrice());
			oneTimeData.setTransactionDate(dailyExpense.getTransactionDate());
			monthlyExpenseService.save(oneTimeData);
		} else {
			model.addAttribute("message", "Failed");
		}
		return "addExpense";

	}

	@RequestMapping(path = "/dailyExpenseReport", method = RequestMethod.GET)
	public String getDailyReport2(HttpServletRequest request, Model model, @RequestParam("loginUser") String loginUser, DailyExpense dailyExpense,
			@RequestParam("page") Optional<Integer> page, @RequestParam("size") Optional<Integer> size, Errors error) {

		int currentPage = page.orElse(1);
		int pageSize = 30; //size.orElse(15);
		HttpSession session = request.getSession();

		// System.out.println(session.getAttribute("myObject"));
		Page<DailyExpense> bookPage = paginationService.findPaginated(session,
				PageRequest.of(currentPage - 1, pageSize));

		model.addAttribute("dailyExpenseResult", bookPage);

		int totalPages = bookPage.getTotalPages();
		if (totalPages > 0) {
			List<Integer> pageNumbers = IntStream.rangeClosed(1, totalPages).boxed().collect(Collectors.toList());
			model.addAttribute("pageNumbers", pageNumbers);
		}

		model.addAttribute("masterSource", masterSourceService.findAll().filter(s -> s.getStatus().equals("A")));
		model.addAttribute("loginUser", loginUser);
		model.addAttribute("totalPages", bookPage.getTotalPages());
		model.addAttribute("currentPage", currentPage);
		model.addAttribute("totalElements", bookPage.getTotalElements());

		return "dailyExpenseReport";
	}
	// form.action
	// +='?fromDate='+document.getElementById("transactionFromDate").value+'&toDate='+document.getElementById("transactionToDate").value;

	@RequestMapping(path = "/dailyExpenseSortedReport", method = RequestMethod.GET)
	public String getDailyExpenseSortedReport(HttpServletRequest request, Model model, FilterData filterData) {

		int currentPage = 1;
		int pageSize = 30;
		HttpSession session = request.getSession();
		Page<DailyExpense> bookPage = paginationService.findDataByDateRange(session, filterData,
				PageRequest.of(currentPage - 1, pageSize));
		model.addAttribute("filterData", filterData);
		model.addAttribute("dailyExpenseResult", bookPage);

		int totalPages = bookPage.getTotalPages();
		if (totalPages > 0) {
			List<Integer> pageNumbers = IntStream.rangeClosed(1, totalPages).boxed().collect(Collectors.toList());
			model.addAttribute("pageNumbers", pageNumbers);
		}

		model.addAttribute("masterSource", masterSourceService.findAll().filter(s -> s.getStatus().equals("A")));
		model.addAttribute("totalPages", bookPage.getTotalPages());
		model.addAttribute("currentPage", currentPage);
		model.addAttribute("totalElements", bookPage.getTotalElements());
		model.addAttribute("loginUser", filterData.getLoginUser());
		return "dailyExpenseReport";
	}
	// @RequestMapping(path = "/dailyExpenseReport", method = RequestMethod.GET)
	/*
	 * public String getDailyReport(Model model, @Valid DailyExpense dailyExpense,
	 * Errors error) {
	 * 
	 * Page<DailyExpense> resultDailyExpense = dailyExpenseService.findAll();
	 * //List<DailyExpense> resultDailyExpense =
	 * dailyExpenseService.findAllByIdDesc();
	 * 
	 * if(resultDailyExpense.getSize() > 0) { //long totalElements =
	 * resultDailyExpense.size(); int totalPages =
	 * resultDailyExpense.getTotalPages(); model.addAttribute("dailyExpenseResult",
	 * resultDailyExpense.getContent()); model.addAttribute("totalElements",
	 * resultDailyExpense.getTotalElements()); model.addAttribute("beginIndex", 1);
	 * model.addAttribute("totalPages", totalPages); return "dailyExpenseReport";
	 * }else { model.addAttribute("masterSource", masterSourceService.findAll());
	 * model.addAttribute("dailyExpenseDetails", new DailyExpense()); return
	 * "addExpense"; }
	 * 
	 * }
	 */

	@RequestMapping(path = "/deleteExpenseById", method = RequestMethod.POST)
	public String deleteItemById(Model model, StockDetails stockDetails) {
		System.out.println("data id " + stockDetails.getItemId());
		stockService.deleteById(stockDetails.getItemId());

		model.addAttribute("stockResult", stockService.findAll());
		model.addAttribute("stockDetails", new StockDetails());

		return "stockData";
	}

	@RequestMapping(path = "/monthlyExpenseReport", method = RequestMethod.GET)
	public String getMonthlyReport(Model model, DailyExpense dailyExpense, @RequestParam("loginUser") String loginUser, HttpServletRequest request,
			@RequestParam("page") Optional<Integer> page, Errors error) {
		int currentPage = page.orElse(1);
		int pageSize = 12;// size.orElse(15);
		HttpSession session = request.getSession();

		// System.out.println(session.getAttribute("myObject"));
		Page<DailyExpense> bookPage = paginationService.getMonthlyExpensePaginated(session,
				PageRequest.of(currentPage - 1, pageSize));
		model.addAttribute("monthlyExpenseResult", bookPage);

		int totalPages = bookPage.getTotalPages();
		if (totalPages > 0) {
			List<Integer> pageNumbers = IntStream.rangeClosed(1, totalPages).boxed().collect(Collectors.toList());
			model.addAttribute("pageNumbers", pageNumbers);
		}
		model.addAttribute("loginUser", loginUser);
		model.addAttribute("totalPages", bookPage.getTotalPages());
		model.addAttribute("currentPage", currentPage);
		model.addAttribute("totalElements", bookPage.getTotalElements());
		return "monthlyExpenseReport";
		// Page<DailyExpense> resultDailyExpense = dailyExpenseService.findAll();
		/*
		 * List<DailyExpense> resultDailyExpense =
		 * dailyExpenseService.findAllExpenseByMonth();
		 * 
		 * if(resultDailyExpense.size() > 0) { long totalElements =
		 * resultDailyExpense.size(); //int totalPages =
		 * resultDailyExpense.getTotalPages();
		 * model.addAttribute("monthlyExpenseResult", resultDailyExpense);
		 * model.addAttribute("totalElements", totalElements);
		 * model.addAttribute("totalPages", 1); return "monthlyExpenseReport"; }else {
		 * model.addAttribute("masterSource", masterSourceService.findAll());
		 * model.addAttribute("dailyExpenseDetails", new DailyExpense()); return
		 * "addExpense"; }
		 */

	}

	@RequestMapping(path = "/budgetOverview", method = RequestMethod.GET)
	public String getBudgetOverview(Model model, MonthlyExpenditure monthlyExpenditure, @RequestParam("loginUser") String loginUser, Errors error) {

		// Page<DailyExpense> resultDailyExpense = dailyExpenseService.findAll();
		List<MonthlyExpenditure> resultDailyExpense = monthlyExpenseService.findAllAvailableSource();
		model.addAttribute("loginUser", loginUser);
		if (resultDailyExpense.size() > 0) {
			long totalElements = resultDailyExpense.size();
			// int totalPages = resultDailyExpense.getTotalPages();
			model.addAttribute("monthlyExpenseResult", resultDailyExpense);
			model.addAttribute("totalElements", totalElements);
			model.addAttribute("totalPages", 1);
			return "budgetOverviewReport";
		} else {
			model.addAttribute("masterSource", masterSourceService.findAll());
			model.addAttribute("dailyExpenseDetails", new DailyExpense());
			return "addExpense";
		}

	}

	@RequestMapping(path = "/dailyExpenseDataReport", method = RequestMethod.GET)
	public List<DailyExpense> getDailyExpenseDataReport(HttpServletRequest request, DailyExpense dailyExpense,
			@RequestParam("page") Optional<Integer> page, @RequestParam("size") Optional<Integer> size) {
		HttpSession session = request.getSession();
		int currentPage = page.orElse(1);
		int pageSize = size.orElse(15);
		// PageRequest of = PageRequest.of(currentPage - 1, pageSize);

		List<DailyExpense> resultDailyExpense = paginationService.getDailyExpenseResult(session, 0);

		// System.out.println(session.getAttribute("myObject"));
		/*
		 * Page<DailyExpense> bookPage = paginationService.findPaginated(session,
		 * PageRequest.of(currentPage - 1, pageSize));
		 * 
		 * model.addAttribute("dailyExpenseResult", bookPage);
		 * 
		 * int totalPages = bookPage.getTotalPages(); if (totalPages > 0) {
		 * List<Integer> pageNumbers = IntStream.rangeClosed(1, totalPages) .boxed()
		 * .collect(Collectors.toList()); model.addAttribute("pageNumbers",
		 * pageNumbers); }
		 * 
		 * model.addAttribute("totalPages", bookPage.getTotalPages());
		 * model.addAttribute("currentPage", currentPage);
		 * model.addAttribute("totalElements", bookPage.getTotalElements());
		 */

		return resultDailyExpense;
	}

	/*
	 * @RequestMapping(path = "/deleteItem", method = RequestMethod.POST) public
	 * String deleteItem(Model model, StockDetails stockDetails) {
	 * 
	 * System.out.println("IN Delete "+ stockDetails);
	 * stockService.delete(stockDetails);
	 * 
	 * model.addAttribute("stockResult", stockService.findAll());
	 * model.addAttribute("stockDetails", new StockDetails());
	 * 
	 * return "stockData"; }
	 */

	/*
	 * @RequestMapping(path = "/userRegister", method = RequestMethod.GET) public
	 * String userRegisterScreen(Model model) { model.addAttribute("userDetails",
	 * new UserDetails()); model.addAttribute("userResult", userService.findAll());
	 * 
	 * return "registerUser"; }
	 * 
	 * @RequestMapping(path = "/saveUserRegister", method = RequestMethod.POST)
	 * public String saveUserRegisterScreen(Model model, UserDetails userDetails) {
	 * userDetails.setUserStatus(true);
	 * 
	 * model.addAttribute(userService.save(userDetails));
	 * 
	 * model.addAttribute("userDetails", new UserDetails());
	 * model.addAttribute("userResult", userService.findAll());
	 * 
	 * 
	 * return "registerUser"; }
	 * 
	 * 
	 * @RequestMapping(path = "/deleteUser", method = RequestMethod.POST) public
	 * String deleteUserDetails(Model model, @ModelAttribute(value = "delUserId")
	 * UserDetails usrDts) {
	 * 
	 * 
	 * userService.deleteById(usrDts.getUserId());
	 * 
	 * model.addAttribute("userDetails", new UserDetails());
	 * model.addAttribute("userResult", userService.findAll());
	 * 
	 * 
	 * return "registerUser"; }
	 */

}
