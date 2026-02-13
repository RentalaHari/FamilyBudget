package com.thymeleaf.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.thymeleaf.entity.Notifications;
import com.thymeleaf.entity.UserDetails;
import com.thymeleaf.services.UserService;
@Controller
//@RestController
//@RequestMapping(path = "/")
public class UserController {

	@Autowired
	private UserService userService;

	@RequestMapping(method = RequestMethod.GET)
	public String homeScreen(Model model) {
		model.addAttribute("userDetails", new UserDetails());
		
		return "login";
	}

	@RequestMapping(path = "/userLogin", method = RequestMethod.POST)
	public String loginScreen(Model model, UserDetails userDetails, HttpSession session, Errors errors) {
		if (userDetails.getUserName() != null && userDetails.getUserName() != null) {
			Optional<UserDetails> details = userService.findByUserName(userDetails.getUserName());

			if (details.isPresent() && details.get().isUserStatus()
					&& details.get().getUserName().equals(userDetails.getUserName())
					&& details.get().getUserPassword().equals(userDetails.getUserPassword())) {

				Iterable<UserDetails> findAll = userService.findAll();
				List<UserDetails> ud = new ArrayList<UserDetails>();
				findAll.forEach(users -> ud.add(users));

				model.addAttribute("userResult", ud);
				model.addAttribute("loginUser", userDetails.getUserName());
				//session.setAttribute("loginUser", userDetails.getUserName());
				return "home";
			}
		} else {
			return "registerUser";
		}

		return "login";
	}

	@RequestMapping(path = "/userHomeScreen", method = RequestMethod.GET)
	public String userHomeScreen(Model model, @RequestParam("loginUser") String usrDts) {
		String userId = usrDts;
		if (userId != null) {
			model.addAttribute("loginUser", usrDts);
			return "home";
		}else {
			return homeScreen(model);
		}
	}

	@RequestMapping(path = "/notifications", method = RequestMethod.GET)
	public String userNotifications(Model model, @RequestParam("loginUser") String usrDts) {
		String userId = usrDts;
		List<Notifications> notifications = userService.getNotifications();
		model.addAttribute("notificationList", notifications);
		if (userId != null) {
			model.addAttribute("loginUser", usrDts);
			return "userNotifications";
		}else {
			return homeScreen(model);
		}
	}
	
	@RequestMapping(path = "/userRegister", method = RequestMethod.GET)
	public String userRegisterScreen(Model model) {
		model.addAttribute("userDetails", new UserDetails());
		model.addAttribute("userResult", userService.findAll());

		return "registerUser";
	}

	@RequestMapping(path = "/saveUserRegister", method = RequestMethod.POST)
	public String saveUserRegisterScreen(Model model, UserDetails userDetails) {
		userDetails.setUserStatus(true);

		model.addAttribute(userService.save(userDetails));

		model.addAttribute("userDetails", new UserDetails());
		model.addAttribute("userResult", userService.findAll());

		return "registerUser";
	}

	@RequestMapping(path = "/deleteUser", method = RequestMethod.POST)
	public String deleteUserDetails(Model model, @ModelAttribute(value = "delUserId") UserDetails usrDts) {

		userService.deleteById(usrDts.getUserId());

		model.addAttribute("userDetails", new UserDetails());
		model.addAttribute("userResult", userService.findAll());

		return "registerUser";
	}
	/*
	@GetMapping(path = "/userData", produces = { "application/json"})
	public List<UserDetails> findAll() {

		List<UserDetails> empList = new ArrayList<UserDetails>();
		Iterable<UserDetails> findAll = userService.findAll();
		findAll.forEach(action -> empList.add(action));
		//return new ResponseEntity<List<UserDetails>>(empList, HttpStatus.ACCEPTED);
		return empList;
	}*/

}
