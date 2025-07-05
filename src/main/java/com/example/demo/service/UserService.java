package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.dao.UserDao;
import com.example.demo.exception.UserException;
import com.example.demo.model.ResponseObjects;
import com.example.demo.model.ResultMessage;
import com.example.demo.model.User;
import com.example.demo.model.UserValidator;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class UserService {

	@Autowired
	private UserDao userDao;

	// test switch language I18n

	//updateStatusUser
	public ResultMessage updateStatusUser(List<User> userList) {

		ResultMessage result = userDao.updateStatusUser(userList);

		return result;
	}


	public ResponseObjects<Object> getAllUsers() {
		ResponseObjects<Object> response = userDao.getAllUsers();
		return response;
	}

	public ResponseObjects<Object> getUserById(int id) {
		if (id <= 0) {
			new ResultMessage("Invalid user ID", "400", ResultMessage.STATUS_ERROR);
		}
		ResponseObjects<Object> response = userDao.getUserById(id);

		return response;
	}

	// add user
	public ResultMessage saveUser(User user) {
		if (user == null) {
			throw new UserException("User data cannot be null", "400", ResultMessage.STATUS_ERROR);
		}
		String validationMessage = UserValidator.validate(user);
		if (!validationMessage.equals("success")) {
			throw new UserException(validationMessage, "400", ResultMessage.STATUS_ERROR);
		}

		//format dob to dd-MM-yyyy

		return userDao.addUser(user);
	}

	public ResultMessage updateUser(User user) {
		if (user == null) {
			throw new UserException("User data cannot be null", "400", ResultMessage.STATUS_ERROR);
		}
		String validationMessage = UserValidator.validate(user);
		if (!validationMessage.equals("success")) {
			throw new UserException(validationMessage, "400", ResultMessage.STATUS_ERROR);
		}
		ResultMessage response = userDao.updateUser(user);
		return response;
	}

	public ResultMessage deleteUser(int id) {
		if (id <= 0) {
			new ResultMessage("Invalid user ID", "400", ResultMessage.STATUS_ERROR);
		}
		ResultMessage resultMessage = userDao.deleteUser(id);
		return resultMessage;
	}

	public ResultMessage verifyUserByDob(String dob) {
		if (dob == null || dob.trim().isEmpty()) {
			return new ResultMessage("Date of Birth is required", "400", "FAIL");
		}

		LocalDate parsedDob;
		try {
			parsedDob = LocalDate.parse(dob, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		} catch (DateTimeParseException e) {
			return new ResultMessage("Invalid Date format. Use yyyy-MM-dd", "400", "FAIL");
		}

		if (parsedDob.isAfter(LocalDate.now())) {
			return new ResultMessage("Date of Birth cannot be in the future", "400", "FAIL");
		}

		int age = LocalDate.now().getYear() - parsedDob.getYear();
		if (age < 1 || age > 120) {
			return new ResultMessage("Invalid age range", "400", "FAIL");
		}

		return userDao.verifyUserByDob(dob);
	}

	public void createUser(User user, String dob) {
		// Validate user object
		if (user == null) {
			throw new IllegalArgumentException("User data cannot be null");
		}

		// Validate name
		validateName(user.getName());

		// Validate and process DOB
		LocalDate dobDate = validateAndParseDob(dob);


		// Set validated data
		user.setDob(dob);
		user.setStatus(user.getStatus() != null && !user.getStatus().trim().isEmpty() 
			? user.getStatus() 
			: "ACTIVE");

		// Save user
		ResultMessage result = userDao.save(user, dob);
		if (!"SUCCESS".equals(result.getStatus())) {
			throw new IllegalArgumentException(result.getMessage());
		}
	}

	private void validateName(String name) {
		if (name == null || name.trim().isEmpty()) {
			throw new IllegalArgumentException("Name is required");
		}
		if (name.length() < 2 || name.length() > 50) {
			throw new IllegalArgumentException("Name must be between 2 and 50 characters");
		}
	}

	private LocalDate validateAndParseDob(String dob) {
		// Validate DOB format
		if (dob == null || dob.trim().isEmpty()) {
			throw new IllegalArgumentException("Date of Birth is required");
		}
		if (!dob.matches("\\d{2}-\\d{2}-\\d{4}")) {
			throw new IllegalArgumentException("Date of Birth must be in dd-MM-yyyy format");
		}

		// Parse and validate DOB
		try {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
			LocalDate dobDate = LocalDate.parse(dob, formatter);

			// Validate date is not in future
			if (dobDate.isAfter(LocalDate.now())) {
				throw new IllegalArgumentException("Date of Birth cannot be in the future");
			}

			return dobDate;
		} catch (DateTimeParseException e) {
			throw new IllegalArgumentException("Invalid date format. Please use dd-MM-yyyy (e.g., 12-02-2024)");
		}
	}



}
