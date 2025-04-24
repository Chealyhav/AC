package com.example.demo.controller;

import java.util.List;

import com.example.demo.model.ResultMessage;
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

	@GetMapping
	public String listUsers(Model model) {
		ResponseObjects<Object> response = userService.getAllUsers();
		model.addAttribute("users", response.getobject());
		return "index";
	}

	@GetMapping("/data")
	@ResponseBody
	public ResponseObjects<Object> getAllUsers() {
		logger.info("Fetching all users");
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
		System.out.println("User: " + res);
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
}