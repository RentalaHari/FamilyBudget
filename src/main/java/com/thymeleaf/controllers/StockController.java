package com.thymeleaf.controllers;

import javax.validation.Valid;

import org.aspectj.lang.annotation.After;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.thymeleaf.entity.StockDetails;
import com.thymeleaf.services.StockService;

@Controller
@RequestMapping(path = "/")
public class StockController {

	@Autowired
	private StockService stockService;

	@After(value = "@annotation(operationContext)", argNames = "operationContext")
	public void afterExecution() {
		
	}
	
	@RequestMapping(path = "/resultItem", method = RequestMethod.GET)
	public String stockResultScreen(Model model) {
//int currentPage = 1;
		Page<StockDetails> page = stockService.findAll();
		
		long totalElements = page.getTotalElements();
		int totalPages = page.getTotalPages();
		model.addAttribute("stockDetails", new StockDetails());
		model.addAttribute("stockResult", page.getContent());
		model.addAttribute("totalElements", totalElements);
		model.addAttribute("totalPages", totalPages);
		//model.addAttribute("currentPage", currentPage);
		//model.addAttribute("stockResult", stockService.findAll());

		return "stockData";
	}

	@RequestMapping(path = "/addItemScreen", method = RequestMethod.GET)
	public String addNewItemScreen(Model model) {
		model.addAttribute("stockDetails", new StockDetails());
		return "addItem";
	}

	@RequestMapping(path = "/addItemSave", method = RequestMethod.POST)
	public String addNewItemSave(Model model, @Valid StockDetails stockDetails, Errors error) {
		if(error != null && error.getErrorCount() >0) {
			System.out.println("In error page ====================>>");
			model.addAttribute("stockResult", stockService.findAll());
			return "stockData";
		}else {
		Iterable<StockDetails> findByItemName = stockService.findByItemName(stockDetails.getItemName());
			if(findByItemName.iterator().hasNext()) {
				
				findByItemName.forEach(item -> {
					if(item.getItemName().toUpperCase().equals(stockDetails.getItemName().toUpperCase())){
						if(stockDetails.getItemInstock() == null ||item.getItemInstock() == null) {
							stockDetails.setItemInstock(0);
							item.setItemInstock(0);
						}
						int stock = item.getItemInstock() + stockDetails.getItemInstock();
						item.setItemInstock(stock);
						if(stockDetails.getItemPrice() != 0.0) {
							item.setItemPrice(stockDetails.getItemPrice());
						}
						if(!stockDetails.getItemType().equals("none")) {
							item.setItemType(stockDetails.getItemType());
						}
						
					}
					stockService.save(item);	
				});
				
				
		}else {
			stockService.save(stockDetails);	
		}
			
		model.addAttribute("stockResult", stockService.findAll());
		model.addAttribute("stockDetails", new StockDetails());
		return "stockData";
		}
	}
	
	@RequestMapping(path = "/deleteById", method = RequestMethod.POST)
	public String deleteItemById(Model model, StockDetails stockDetails) {
		System.out.println("data id "+stockDetails.getItemId());
		stockService.deleteById(stockDetails.getItemId());
		
		model.addAttribute("stockResult", stockService.findAll());
		model.addAttribute("stockDetails", new StockDetails());
		
		return "stockData";
	}
	
	/*
	@RequestMapping(path = "/deleteItem", method = RequestMethod.POST)
	public String deleteItem(Model model, StockDetails stockDetails) {
		
		System.out.println("IN Delete "+ stockDetails);
		stockService.delete(stockDetails);
		
		model.addAttribute("stockResult", stockService.findAll());
		model.addAttribute("stockDetails", new StockDetails());
		
		return "stockData";
	}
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
