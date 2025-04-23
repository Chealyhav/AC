package com.example.demo.service;

import java.util.List;

import com.example.demo.exception.UserException;
import com.example.demo.model.ResponseObjects;
import com.example.demo.model.ResultMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.dao.UserDao;
import com.example.demo.model.User;
import com.example.demo.model.UserValidator;

@Service
public class UserService {

	@Autowired
	private UserDao userDao;

	// get all users
	public ResponseObjects<List<User>> getAllUsers() {
		try {
			List<User> users = userDao.getAllUsers();
			return new ResponseObjects<>("Users retrieved successfully", "200", ResultMessage.STATUS_SUCCESS, users);
		} catch (Exception e) {
			return new ResponseObjects<>("Error retrieving users", "500", ResultMessage.STATUS_ERROR, null);
		}
	}

	public ResponseObjects<User> getUserById(int id) {
		if (id <= 0) {
			return new ResponseObjects<>("Invalid user ID", "400", ResultMessage.STATUS_ERROR, null);
		}
		try {
			User user = userDao.getUserById(id);
			if (user == null) {
				return new ResponseObjects<>("User not found", "404", ResultMessage.STATUS_ERROR, null);
			}
			return new ResponseObjects<>("User retrieved successfully", "200", ResultMessage.STATUS_SUCCESS, user);
		} catch (Exception e) {
			return new ResponseObjects<>(e.getMessage(), "500", ResultMessage.STATUS_ERROR, null);
		}
	}

	// add user
	public ResponseObjects<User> saveUser(User user) {
		String validationMessage = UserValidator.validate(user);
		if (!validationMessage.equals("ok")) {
			return new ResponseObjects<>(validationMessage, "400", ResultMessage.STATUS_ERROR, null);
		}
		try {
			userDao.addUser(user);
			return new ResponseObjects<>("User created successfully", "201", ResultMessage.STATUS_SUCCESS, user);
		} catch (Exception e) {
			return new ResponseObjects<>("Error creating user", "500", ResultMessage.STATUS_ERROR, null);
		}
	}

	// update user
	public ResponseObjects<User> updateUser(User user) {
		try {
			User existingUser = userDao.getUserById(user.getId());
			if (existingUser == null) {
				return new ResponseObjects<>("User not found", "404", ResultMessage.STATUS_ERROR, null);
			}
			userDao.updateUser(user);
			return new ResponseObjects<>("User updated successfully", "200", ResultMessage.STATUS_SUCCESS, user);
		} catch (Exception e) {
			return new ResponseObjects<>("Error updating user", "500", ResultMessage.STATUS_ERROR, null);
		}
	}

	public ResponseObjects<Boolean> deleteUser(int id) {
		try {
			User user = userDao.getUserById(id);
			if (user == null) {
				return new ResponseObjects<>("User not found", "404", ResultMessage.STATUS_ERROR, null);
			}
			userDao.deleteUser(id);
			return new ResponseObjects<>("User deleted successfully", "200", ResultMessage.STATUS_SUCCESS, true);
		} catch (Exception e) {
			return new ResponseObjects<>("Error deleting user", "500", ResultMessage.STATUS_ERROR, null);
		}
	}
}
