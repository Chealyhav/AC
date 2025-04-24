package com.example.demo.service;

import java.time.LocalDate;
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
	public ResponseObjects<Object> getAllUsers() {
			ResponseObjects<Object> response = userDao.getAllUsers();
			return response;
	}

	public ResponseObjects<Object> getUserById(int id) {
		if (id <= 0) {
			throw new UserException("Invalid user ID", "400", ResultMessage.STATUS_ERROR);
		}
		ResponseObjects<Object> response = userDao.getUserById(id);

	   return response;
	}

	// add user
	public ResultMessage saveUser(User user) {
//		if (user == null) {
//			throw new UserException("User data cannot be null", "400", ResultMessage.STATUS_ERROR);
//		}
//		String validationMessage = UserValidator.validate(user);
//		if (!validationMessage.equals("ok")) {
//			throw new UserException(validationMessage, "400", ResultMessage.STATUS_ERROR);
//		}
		return userDao.addUser(user);
	}

	// update user
	public ResultMessage updateUser(User user) {
		if (user == null) {
			throw new UserException("User data cannot be null", "400", ResultMessage.STATUS_ERROR);
		}

		String validationMessage = UserValidator.validate(user);
		if (!validationMessage.equals("ok")) {
			throw new UserException(validationMessage, "400", ResultMessage.STATUS_ERROR);
		}

		return userDao.updateUser(user);
	}

	public ResultMessage deleteUser(int id) {

		ResultMessage resultMessage = userDao.deleteUser(id);

		return resultMessage;
	}
}


