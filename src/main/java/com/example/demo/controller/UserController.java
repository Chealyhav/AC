package com.example.demo.controller;

import java.util.List;
import java.util.Locale;

import com.example.demo.exception.UserException;
import com.example.demo.model.ResultMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.ResponseObjects;
import com.example.demo.model.User;
import com.example.demo.service.UserService;

@Controller
@RequestMapping("/users")
public class UserController {

	@Autowired
	private UserService userService;
	@Autowired
	private MessageSource messageSource;

	// call use logger
	private static final Logger logger = LoggerFactory.getLogger(UserController.class);


	@PostMapping("/user_status")
	public ResponseEntity<ResultMessage> updateUserStatus(@RequestBody List<User> users) {
		ResultMessage rm = userService.updateStatusUser(users);
		return ResponseEntity.ok(rm);
	}

	// get page
	@GetMapping("/test")
	public String greetPage() {
		return "test";
	}


	//make form verify user with dob and chapcha ex: 123456


	@GetMapping("/greet")
	public String greet(@RequestParam(name = "name", defaultValue = "User") String name,
						Locale locale,
						Model model) {
		String greetingEn = messageSource.getMessage("greeting.message_en.properties", new Object[]{name}, locale);
		String greetingKh = messageSource.getMessage("greeting.message_kh.properties", new Object[]{name}, locale);
		model.addAttribute("greetingEn", greetingEn);
		model.addAttribute("greetingKh", greetingKh);
		model.addAttribute("name", name);
		return "greet";
	}

	//test
//	@RequestMapping(value = "/test", method = RequestMethod.GET)
//	public String test(Model model) {
//		model.addAttribute("id", "test1");
//		return "test";
//	}

	@GetMapping
	public String listUsers(Model model) {
		ResponseObjects<Object> response = userService.getAllUsers();
		model.addAttribute("users", response.getHttpStatus());
		return "index";
	}

	@GetMapping("/data")
	@ResponseBody
	public ResponseObjects<Object> getAllUsers() {

		ResponseObjects<Object> response = userService.getAllUsers();
		return response;
	}

	@GetMapping("/{id}")
	@ResponseBody
	public ResponseObjects<Object> getUserById(@PathVariable("id") int id) {
		return userService.getUserById(id);
	}

	@PostMapping
	@ResponseBody
	public ResultMessage createUser(@RequestBody User user) {
		ResultMessage res = userService.saveUser(user);

		return res;
	}

	@PutMapping("/{id}")
	@ResponseBody
	public ResultMessage updateUser(@PathVariable("id") int id, @RequestBody User user) {
		user.setId(id);
		return userService.updateUser(user);
	}

	@DeleteMapping("/{id}")
	@ResponseBody
	public ResultMessage deleteUser(@PathVariable("id") int id) {
		return userService.deleteUser(id);
	}


	@GetMapping("/verify")
	public String showVerificationPage(Model model) {
		return "verify";
	}

	@PostMapping("/verify-dob")
	public String verifyUserByDob(
			@RequestParam("dob") String dob,
			@RequestParam("captcha") String captcha,
			Model model
	) {
		// Optional: basic CAPTCHA validation
		if (!"123456".equals(captcha)) {
			model.addAttribute("captchaError", "Invalid captcha.");
			return "verify";
		}

		ResultMessage resultMessage = userService.verifyUserByDob(dob);
		model.addAttribute("resultMessage", resultMessage);
		return "verify";
	}

	@GetMapping("/form")
	public String showForm(Model model) {
		model.addAttribute("user", new User());
		return "user-form";
	}

	@PostMapping("/save")
	public String saveUser(@ModelAttribute User user, @RequestParam("dob") String dob, Model model) {
		try {
			logger.info("Attempting to save user: {}", user.getName());
			userService.createUser(user, dob);
			logger.info("User saved successfully: {}", user.getName());
			model.addAttribute("message", "User saved successfully!");
			model.addAttribute("user", new User()); // Clear form after successful save
		} catch (IllegalArgumentException e) {
			logger.error("Validation error: {}", e.getMessage());
			model.addAttribute("error", e.getMessage());
			model.addAttribute("user", user); // Keep form data on error
			return "user-form";
		} catch (Exception e) {
			logger.error("Unexpected error: {}", e.getMessage(), e);
			model.addAttribute("error", "An unexpected error occurred");
			model.addAttribute("user", user);
			return "user-form";
		}
		return "user-form";
	}
}