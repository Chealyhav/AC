package com.example.demo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import com.example.demo.model.User;

@Repository
public class UserDao {
	
	@Autowired
	private DataSource dataSource;
	
	public List<User> getAllUsers() {
		List<User> users = new ArrayList<>();
		String sql = "SELECT * FROM users ORDER BY id";
		
		try (Connection conn = dataSource.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql);
			 ResultSet rs = ps.executeQuery()) {
			
			while (rs.next()) {
				User user = new User();
				user.setId(rs.getInt("id"));
				user.setName(rs.getString("name"));
				user.setDob(rs.getString("dob"));
				user.setAge(rs.getInt("age"));
				user.setPhone(rs.getString("phone"));
				user.setAddress(rs.getString("address"));
				users.add(user);
			}
		} catch (SQLException e) {
			e.printStackTrace();
			throw new RuntimeException("Error fetching users", e);
		}
		return users;
	}
	
	public User getUserById(int id) {
		String sql = "SELECT * FROM users WHERE id = ?";
		try (Connection conn = dataSource.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					User user = new User();
					user.setId(rs.getInt("id"));
					user.setName(rs.getString("name"));
					user.setDob(rs.getString("dob"));
					user.setAge(rs.getInt("age"));
					user.setPhone(rs.getString("phone"));
					user.setAddress(rs.getString("address"));
					return user;
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
			throw new RuntimeException("Error fetching user with id: " + id, e);
		}
		return null;
	}
	
	public void addUser(User user) {
		String sql = "INSERT INTO users (name, dob, age, phone, address) VALUES (?, ?, ?, ?, ?)";

		try (Connection conn = dataSource.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, user.getName());
			ps.setString(2, user.getDob());
			ps.setInt(3, user.getAge());
			ps.setString(4, user.getPhone());
			ps.setString(5, user.getAddress());
			int affectedRows = ps.executeUpdate();
			if (affectedRows == 0) {
				throw new SQLException("Creating user failed, no rows affected.");
			}
			try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
				if (generatedKeys.next()) {
					user.setId(generatedKeys.getInt(1));
				} else {
					throw new SQLException("Creating user failed, no ID obtained.");
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
			throw new RuntimeException("Error creating user", e);
		}
	}
	
	public void updateUser(User user) {
		String sql = "UPDATE users SET name = ?, dob = ?, age = ?, phone = ?, address = ? WHERE id = ?";
		
		try (Connection conn = dataSource.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {
			
			ps.setString(1, user.getName());
			ps.setString(2, user.getDob());
			ps.setInt(3, user.getAge());
			ps.setString(4, user.getPhone());
			ps.setString(5, user.getAddress());
			ps.setInt(6, user.getId());
			
			int affectedRows = ps.executeUpdate();
			if (affectedRows == 0) {
				throw new SQLException("Updating user failed, no rows affected.");
			}
		} catch (SQLException e) {
			e.printStackTrace();
			throw new RuntimeException("Error updating user", e);
		}
	}
	
	public void deleteUser(int id) {
		String sql = "DELETE FROM users WHERE id = ?";
		
		try (Connection conn = dataSource.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {
			
			ps.setInt(1, id);
			
			int affectedRows = ps.executeUpdate();
			if (affectedRows == 0) {
				throw new SQLException("Deleting user failed, no rows affected.");
			}
		} catch (SQLException e) {
			e.printStackTrace();
			throw new RuntimeException("Error deleting user", e);
		}
	}
}
