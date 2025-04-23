package com.example.demo.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import com.example.demo.controller.UserController;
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

	public List<User> getAllUsers() {
		List<User> users = new ArrayList<>();
		String sql = "{call get_all_users ()}";
		try (Connection conn = dataSource.getConnection();
			CallableStatement cs = conn.prepareCall(sql);
			ResultSet rs = cs.executeQuery()) {
			while (rs.next()) {
				User user = new User();
				user.setId(rs.getInt("id"));
				user.setName(rs.getString("name"));
				user.setDob(rs.getDate("dob"));
				user.setAge(rs.getInt("age"));
				user.setPhone(rs.getString("phone"));
				user.setAddress(rs.getString("address"));
				users.add(user);
			}
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("sql",e);
			System.out.println("Error fetching user: " + e.getMessage());
		}
		return users;
	}

	public User getUserById(int id) {
		String sql = "{call get_by_id(?, ?)}";
		try (Connection conn = dataSource.getConnection();
		    CallableStatement cs = conn.prepareCall(sql)) {
			System.out.println(cs);
			logger.error(cs.toString());
			cs.setInt(1, id);
//			cs.registerOutParameter(2, Types.VARCHAR); // OUT
			try (ResultSet rs = cs.executeQuery()) {
				if (rs.next()) {
					User user = new User();
					user.setId(rs.getInt("id"));
					user.setName(rs.getString("name"));
					user.setDob(rs.getDate("dob"));
					user.setAge(rs.getInt("age"));
					user.setPhone(rs.getString("phone"));
					user.setAddress(rs.getString("address"));
					return user;
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("Error fetching user by ID: " + e.getMessage());

		}
		return null;
	}

	public void addUser(User user) {
		String sql = "{call add_user(?, ?, ?, ?, ?)}";
		try (Connection conn = dataSource.getConnection();
			CallableStatement cs = conn.prepareCall(sql)) {
			cs.setString(1, user.getName());
			cs.setDate(2, (Date) user.getDob());
			cs.setInt(3, user.getAge());
			cs.setString(4, user.getPhone());
			cs.setString(5, user.getAddress());
			int affectedRows = cs.executeUpdate();
			if (affectedRows == 0) {
				System.out.println("Error creating user");
			}
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("Error creating user" + e.getMessage());
		}
	}

	public void updateUser(User user) {
		String sql = "{call update_user(?, ?, ?, ?, ?, ?)}";
		try (Connection conn = dataSource.getConnection(); CallableStatement cs = conn.prepareCall(sql)) {
			cs.setString(1, user.getName());
			cs.setDate(2, (Date) user.getDob());
			cs.setInt(3, user.getAge());
			cs.setString(4, user.getPhone());
			cs.setString(5, user.getAddress());
			cs.setInt(6, user.getId());
			int affectedRows = cs.executeUpdate();
			if (affectedRows == 0) {
				System.out.println("Error updating user");
			}
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("Error updating user" + e.getMessage());
		}
	}

	public User deleteUser(int id) {
		String sql = "{call delete_user(?)}";
		try (Connection conn = dataSource.getConnection(); CallableStatement cs = conn.prepareCall(sql)) {
			cs.setInt(1, id);
			int affectedRows = cs.executeUpdate();
			if (affectedRows == 0) {
				System.out.println("Error deleting user");
			} else {
				System.out.println("User deleted successfully");
			}
			return null;
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("Error deleting user" + e.getMessage());
		}
		return null;
	}

}
