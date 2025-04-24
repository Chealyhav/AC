package com.example.demo.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import com.example.demo.controller.UserController;
import com.example.demo.model.ResponseObjects;
import com.example.demo.model.ResultMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.example.demo.model.User;

@Repository
public class UserDao {

	private static final Logger logger = LoggerFactory.getLogger(UserController.class);

	@Autowired
	private DataSource dataSource;

	public ResponseObjects<Object> getAllUsers() {
		List<User> users = new ArrayList<>();
		String sql = "{call get_all_users(?)}";
		try (Connection conn = dataSource.getConnection();
			 CallableStatement cs = conn.prepareCall(sql)) {
			cs.registerOutParameter(1, Types.VARCHAR);
			try (ResultSet rs = cs.executeQuery()) {
				while (rs.next()) {
					User user = new User();
					user.setId(rs.getInt("id"));
					user.setName(rs.getString("name"));
					user.setDob(rs.getDate("dob").toLocalDate());
					user.setAge(rs.getInt("age"));
					user.setPhone(rs.getString("phone"));
					user.setAddress(rs.getString("address"));
					users.add(user);
				}
			}
			String message = cs.getString(1);
			if (users.isEmpty()) {
				return new ResponseObjects<>(message, "404", ResultMessage.STATUS_FAIL, null);
			}
			return new ResponseObjects<>(message, "200", ResultMessage.STATUS_SUCCESS, users);
		} catch (SQLException e) {
			e.printStackTrace();
			String errorMessage = e.getMessage();
			if (errorMessage.contains("SQLSTATE[45000]")) {
				return new ResponseObjects<>(errorMessage.substring(errorMessage.indexOf(":") + 1).trim(), "400", ResultMessage.STATUS_ERROR, null);
			}
			return new ResponseObjects<>("Database error: " + e.getMessage(), "500", ResultMessage.STATUS_ERROR, null);
		}
	}

	public ResponseObjects<Object> getUserById(int id) {
		String sql = "{call get_by_id(?, ?)}";
		try (Connection conn = dataSource.getConnection();
			 CallableStatement cs = conn.prepareCall(sql)) {
			System.out.println("SQL: " + sql);
			logger.error(cs.toString());
			cs.setInt(1, id);
			cs.registerOutParameter(2, Types.VARCHAR);
			try (ResultSet rs = cs.executeQuery()) {
				if (rs.next()) {
					User user = new User();
					user.setId(rs.getInt("id"));
					user.setName(rs.getString("name"));
					user.setDob(rs.getDate("dob").toLocalDate());
					user.setAge(rs.getInt("age"));
					user.setPhone(rs.getString("phone"));
					user.setAddress(rs.getString("address"));


			       String message = cs.getString(2);
					if (message.contains("successfully")) {
						return new ResponseObjects<>("User retrieved successfully", "200", ResultMessage.STATUS_SUCCESS, user);
					} else {
						return new ResponseObjects<>(message, "404", ResultMessage.STATUS_FAIL, null);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("Error fetching user by ID: " + e.getMessage());
			return new ResponseObjects<>("Error fetching user by ID", "500", ResultMessage.STATUS_ERROR, null);

		}
		return new ResponseObjects<>("User not found", "404", ResultMessage.STATUS_FAIL, null);
	}

	public ResultMessage addUser(User user) {
		String sql = "{call create_user(?, ?, ?, ?, ?, ?)}";
		try (Connection conn = dataSource.getConnection();
			 CallableStatement cs = conn.prepareCall(sql)) {
			cs.setString(1, user.getName());
			cs.setDate(2, Date.valueOf(user.getDob()));
			cs.setInt(3, user.getAge());
			cs.setString(4, user.getPhone());
			cs.setString(5, user.getAddress());
			cs.registerOutParameter(6, Types.VARCHAR);

			cs.execute();
			String message = cs.getString(6);
			System.out.println("Message: " + message);
			if (message.contains("successfully")) {
				logger.info("User added successfully: " + message);
				return new ResultMessage(message, "200", "SUCCESS");
			} else {
				logger.error("Error adding user: " + message);
				return new ResultMessage(message, "400", "ERROR");
			}

		} catch (Exception e) {
			logger.error("error adding user ex: " + e.getMessage());

			return new ResultMessage("An unexpected error occurred", "500", "ERROR");
		}
	}

	public ResultMessage updateUser(User user) {
		String sql = "{call update_user(?, ?, ?, ?, ?, ?, ?)}";
		try (Connection conn = dataSource.getConnection(); CallableStatement cs = conn.prepareCall(sql)) {
			cs.setInt(1, user.getId());
			cs.setString(2, user.getName());
			cs.setDate(3, Date.valueOf(user.getDob()));
			cs.setInt(4, user.getAge());
			cs.setString(5, user.getPhone());
			cs.setString(6, user.getAddress());
			cs.registerOutParameter(7, Types.VARCHAR);
			cs.execute();
			String message = cs.getString(7);
//			if (message.contains("successfully")) {
//				return new ResultMessage(message, "0", "SUCCESS");
//			} else {
//				return new ResultMessage(message, "-1", "ERROR");
//			}
			return new ResultMessage(message, "200", "SUCCESS");
		} catch (Exception e) {
			e.printStackTrace();
//			String errorMessage = e.getMessage();
//			if (errorMessage.contains("SQLSTATE[45000]")) {
//				return new ResultMessage(errorMessage.substring(errorMessage.indexOf(":") + 1).trim(), "400", "ERROR");
//			}
			return new ResultMessage(e.getMessage(), "500", "ERROR");

		}
	}

	public ResultMessage deleteUser(int id) {
		String sql = "{call delete_user(?, ?)}";
		try (Connection conn = dataSource.getConnection(); CallableStatement cs = conn.prepareCall(sql)) {
			cs.setInt(1, id);
			cs.registerOutParameter(2, Types.VARCHAR);
			cs.execute();
			String message = cs.getString(2);
			if (message.contains("successfully")) {
				return new ResultMessage(message, "0", "SUCCESS");
			} else {
				return new ResultMessage(message, "-1", "ERROR");
			}
		} catch (SQLException e) {
            String errorMessage = e.getMessage();
            if (errorMessage.contains("SQLSTATE '23000'")) {
                return new ResultMessage("User with this name or date of birth already exists", "409", "ERROR");
            } else {
                return new ResultMessage(errorMessage, "500", "ERROR");
            }
        }
		catch (Exception e) {
			e.printStackTrace();
			return new ResultMessage("An unexpected error occurred", "500", "ERROR");
		}
	}

}













