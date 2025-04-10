package com.example.demo.controller;

import java.util.List;
import com.example.demo.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.model.User;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

//name is index.jsp
//path is /WEB-INF/views/index.jsp
@Controller
public class HomeController {

	@Autowired
    UserService userService;


    HomeController(UserService userService) {
        this.userService = userService;
    }


	@GetMapping("/")
	public String homePage(Model model) {

		List<User> userList = userService.getAllUsers();

		model.addAttribute("userList", userList);
		return "index";
	}
	
 
	@PostMapping("/add")
	public String postPage(User user) {
		if (user == null) {
			System.out.println("User object is null");
			return "add";
		}
		try {
			userService.saveUser(user);
			System.out.println("User added successfully");
			return "index";
		} catch (Exception e) {
			System.out.println("Error adding user: " + e.getMessage());
			e.printStackTrace();
		}
		return "add";
	}
	
	//put
	@GetMapping("/edit") 
	public String putPage(Model model) {

		return "edit";
	}
	
}
