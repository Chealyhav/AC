package com.example.demo.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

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


	// Method to update user status
	public ResultMessage updateStatusUser(List<User> userList) {
		String sql = "{call update_status_user(?, ?, ?, ?, ?)}";
		ResultMessage rm = null;
		try (Connection conn = dataSource.getConnection()) {
			for (User user : userList) {
				try (CallableStatement cs = conn.prepareCall(sql)) {
					cs.setInt(1, user.getId());
					cs.setInt(2, Integer.parseInt(user.getStatus())); // assuming "1" or "0"

					cs.registerOutParameter(3, Types.VARCHAR); // p_message
					cs.registerOutParameter(4, Types.INTEGER); // p_code
					cs.registerOutParameter(5, Types.VARCHAR); // p_status

					cs.execute();

					String message = cs.getString(3);
					String code = String.valueOf(cs.getInt(4));
					String status = cs.getString(5);

					 rm = new ResultMessage(message, code, status);

				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
			rm.setMessage("Internal server error");
		}

		return rm;
	}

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
					user.setDob(rs.getString("dob"));
					user.setAge(String.valueOf(rs.getInt("age")));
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
			return new ResponseObjects<>("internal server error", "500", ResultMessage.STATUS_ERROR, null);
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
					user.setDob(rs.getString("dob"));
					user.setAge(String.valueOf(rs.getInt("age")));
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
		String sql = "{call create_user(?, ?, ?, ?, ?, ?, ?, ?)}";
		try (Connection conn = dataSource.getConnection();
			 CallableStatement cs = conn.prepareCall(sql)) {
			cs.setString(1, user.getName());
			cs.setDate(2, Date.valueOf(user.getDob()));
			cs.setInt(3, Integer.parseInt(user.getAge()));
			cs.setString(4, user.getPhone());
			cs.setString(5, user.getAddress());
			cs.registerOutParameter(6, Types.VARCHAR);
			cs.registerOutParameter(7, Types.INTEGER);
			cs.registerOutParameter(8, Types.VARCHAR);
			cs.execute();
			String message = cs.getString(6);
			String code = String.valueOf(cs.getInt(7));
			String status = cs.getString(8);
           System.out.println("Code: " + code);
			if (status != null && status.equals("SUCCESS")) {
				return new ResultMessage(message, code, status);
			} else {
				logger.error("Error code1: " + code);
				return new ResultMessage(message, code, status);
			}
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Error code2: " + e.getMessage());
			return new ResultMessage("internal server error", "500", "ERROR");
		}
	}

	public ResultMessage updateUser(User user) {
		String sql = "{call update_user(?, ?, ?, ?, ?, ?, ?, ?, ?)}";
		try (Connection conn = dataSource.getConnection(); CallableStatement cs = conn.prepareCall(sql)) {
			cs.setInt(1, user.getId());
			cs.setString(2, user.getName());
			cs.setDate(3, Date.valueOf(user.getDob()));
			cs.setInt(4, Integer.parseInt(user.getAge()));
			cs.setString(5, user.getPhone());
			cs.setString(6, user.getAddress());
			cs.registerOutParameter(7, Types.VARCHAR);
			cs.registerOutParameter(8, Types.INTEGER);
			cs.registerOutParameter(9, Types.VARCHAR);
			cs.execute();
			String message = cs.getString(7);
			String code = String.valueOf(cs.getInt(8));
			String status = cs.getString(9);
			if (status != null && status.equals("SUCCESS")) {
				return new ResultMessage(message, code, status);
			} else {
				return new ResultMessage(message, code, status);
			}
		} catch (Exception e) {
			e.printStackTrace();
			return new ResultMessage("internal server error", "500", "ERROR");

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
		}
		catch (Exception e) {
			e.printStackTrace();
			return new ResultMessage("An unexpected error occurred", "500", "ERROR");
		}
	}

    
    public ResultMessage verifyUserByDob(String dob) {
        String sql = "{call verify_user_by_dob(?, ?, ?)}";
        try (Connection conn = dataSource.getConnection(); CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, dob);
            cs.registerOutParameter(2, Types.VARCHAR);
            cs.registerOutParameter(3, Types.VARCHAR);
            cs.execute();
            String message = cs.getString(2);
            String status = cs.getString(3);
            if (status != null && status.equals("SUCCESS")) {
                return new ResultMessage(message, "200", status);
            } else {
                return new ResultMessage(message, "404", "FAIL");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return new ResultMessage("Internal server error", "500", "ERROR");
        }
    }


	public ResultMessage save(User user, String dob) {
		try {

			// Log the save operation with proper formatting
			logger.info("User saved: {}, DOB: {}",
				user.getName(), dob);
			
			// Here you would typically save to database
			// For now, just log the operation
			return new ResultMessage("User saved successfully", "200", "SUCCESS");
		} catch (Exception e) {
			logger.error("Error saving user: {}", e.getMessage(), e);
			return new ResultMessage("Error saving user", "500", "ERROR");
		}
	}

}













