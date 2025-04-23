package com.example.demo.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.demo.model.ResponseObjects;
import com.example.demo.model.User;
import com.example.demo.service.UserService;

@Controller
@RequestMapping("/users")
public class UserController {

	@Autowired
	private UserService userService;

	// call use logger
	private static final Logger logger = LoggerFactory.getLogger(UserController.class);

	@GetMapping("/test-log")
	public String testLog() {
		logger.info("✅ Test log message working");
		logger.error("❌ Test log message working");
		return "Logging is working!";
	}

	@GetMapping
	public String listUsers(Model model) {
		ResponseObjects<List<User>> response = userService.getAllUsers();
		model.addAttribute("users", response.getobject());
		return "index";
	}

	@GetMapping("/data")
	@ResponseBody
	public ResponseObjects<List<User>> getAllUsers() {
		return userService.getAllUsers();
	}

	@GetMapping("/{id}")
	@ResponseBody
	public ResponseObjects<User> getUserById(@PathVariable("id") int id) {
		return userService.getUserById(id);
	}

	@PostMapping
	@ResponseBody
	public ResponseObjects<User> createUser(@RequestBody User user) {
		return userService.saveUser(user);
	}

	@PutMapping("/{id}")
	@ResponseBody
	public ResponseObjects<User> updateUser(@PathVariable("id") int id, @RequestBody User user) {
		user.setId(id);
		return userService.updateUser(user);
	}

	@DeleteMapping("/{id}")
	@ResponseBody
	public ResponseObjects<Boolean> deleteUser(@PathVariable("id") int id) {
		return userService.deleteUser(id);
	}
}