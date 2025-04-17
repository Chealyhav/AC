package com.example.demo.controller;

import com.example.demo.model.ResponseObject;
import com.example.demo.model.ResultMessage;
import com.example.demo.model.User;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public String listUsers(Model model) {
        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        return "index";
    }

    @GetMapping("/data")
    @ResponseBody
    public ResponseEntity<ResponseObject> getAllUsers() {
        try {
            List<User> users = userService.getAllUsers();
            return ResponseEntity.ok(new ResponseObject("Users retrieved successfully", "200", "SUCCESS", users));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ResponseObject("Failed to retrieve users: " + e.getMessage(), "400", "ERROR", e));
        }
    }

    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<ResponseObject> getUserById(@PathVariable int id) {
        try {
            User user = userService.getUserById(id);
            if (user != null) {
                return ResponseEntity.ok(new ResponseObject("User retrieved successfully", "200", "SUCCESS", user));
            } else {
                return ResponseEntity.badRequest()
                        .body(new ResponseObject("User not found", "404", "ERROR", null));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ResponseObject("Failed to retrieve user: " + e.getMessage(), "400", "ERROR", e));
        }
    }

    @PostMapping
    @ResponseBody
    public ResponseEntity<ResponseObject> createUser(@RequestBody User user) {
        try {
            userService.saveUser(user);
            return ResponseEntity.ok(new ResponseObject("User created successfully", "201", "SUCCESS", user));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ResponseObject( "Error" + e.getMessage(), "400", "ERROR",user));
        }
    }

    //edit user
    @GetMapping("/edit/{id}")
    public String editUser(@PathVariable int id, Model model) {
       try{
              User user = userService.getUserById(id);
              System.out.println("User ID: " + id);
              model.addAttribute("user", id);
              return "index";
         } catch (Exception e) {
              model.addAttribute("error", "Failed to retrieve user: " + e.getMessage());
              return "error";
       }

    }

    @PutMapping("/{id}")
    @ResponseBody
    public ResponseEntity<ResultMessage> updateUser(@PathVariable int id, @RequestBody User user) {
        try {
            user.setId(id);
            userService.updateUser(user);
            return ResponseEntity.ok(new ResultMessage("User updated successfully", "200", "SUCCESS"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ResultMessage("Failed to update user: " + e.getMessage(), "400", "ERROR"));
        }
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public ResponseEntity<ResultMessage> deleteUser(@PathVariable int id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(new ResultMessage("User deleted successfully", "200", "SUCCESS"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ResultMessage("Failed to delete user: " + e.getMessage(), "400", "ERROR"));
        }
    }
} 