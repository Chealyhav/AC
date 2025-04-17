package com.example.demo.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.demo.dao.UserDao;
import com.example.demo.model.User;

@Service
public class UserService {
	
	@Autowired
	private UserDao userDao;
	
	//get all users
	public List<User> getAllUsers() {
		if (userDao.getAllUsers().isEmpty()) {
			throw new IllegalArgumentException("No users found");
		}else {
			System.out.println("Fetching all users");
			return userDao.getAllUsers();
		}
	}
	public User getUserById(int id) {
       if(id <= 0 ) {
		   throw new IllegalArgumentException("User not found");
	   }else{
		   return userDao.getUserById(id);
	   }
	}
	
	//add user
	public Boolean saveUser(User user) {

		   //check name  and dob in user database not duplicate
		   userDao.getAllUsers().forEach(u -> {
			   if(u.getName().equals(user.getName()) && u.getDob().equals(user.getDob())) {
				   throw new IllegalArgumentException("User with same name and DOB already exists");
			   }
		   });
		   if(user.getName() == null || user.getDob() == null) {

			   throw new IllegalArgumentException("Name and DOB cannot be null");
		   }
		   if(user.getName().isEmpty() || user.getDob().isEmpty()) {
			   throw new IllegalArgumentException("Name and DOB cannot be empty");
		   }
		   if(user.getAge() <= 0) {
			   throw new IllegalArgumentException("Age must be greater than zero");
		   }
		   if(user.getPhone().length() != 10) {
			   throw new IllegalArgumentException("Phone number must be 10 digits");
		   }
		   if(user.getAddress().isEmpty()) {
			   throw new IllegalArgumentException("Address cannot be empty");
		   }
		   if(user.getId() != 0) {
			   throw new IllegalArgumentException("User ID cannot be set for new user");
		   }
		   if(userDao.getUserById(user.getId()) != null) {
			   throw new IllegalArgumentException("Error creating user");
		   }else {
			   System.out.println("User created successfully");
			   userDao.addUser(user);
			   return true;
		   }
    }

	//update user
	public User updateUser(User user) {
		if (user.getId() == 0) {
			throw new IllegalArgumentException("User ID cannot be zero for update");
		}else {
			userDao.updateUser(user);
		}

		return user;
	}
	
	//delete user
	public void deleteUser(int id) {
		userDao.deleteUser(id);
	}
}
