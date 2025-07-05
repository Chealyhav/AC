package com.example.demo.model;

import java.time.LocalDate;
import java.util.Date;

public class User {
	private Integer id;
	private String name;
	private String email;
	private String phone;
	private String dob;
	private String age;
	private String address;
	private String password;
	private String status;
	private Date createdAt;
	private Date updatedAt;
	private String requestId;
	private String otp;

	// Default constructor
	public User() {
		this.createdAt = new Date();
		this.updatedAt = new Date();
	}

	// Constructor with basic fields
	public User(int id, String name, String email, String phone, String dob, String age, String address, String status) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.phone = phone;
		this.dob = dob;
		this.age = age;
		this.address = address;
		this.status = status;
		this.createdAt = new Date();
		this.updatedAt = new Date();
	}

	// Full constructor
	public User(int id, String name, String email, String phone, String dob, String age, String address,
				String password, String status, Date createdAt, Date updatedAt) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.phone = phone;
		this.dob = dob;
		this.age = age;
		this.address = address;
		this.password = password;
		this.status = status;
		this.createdAt = createdAt != null ? createdAt : new Date();
		this.updatedAt = updatedAt != null ? updatedAt : new Date();
	}

	// Getters and Setters
	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getDob() {
		return dob;
	}

	public void setDob(String dob) {
		this.dob = dob;
	}

	public String getAge() {
		return age;
	}

	public void setAge(String age) {
		this.age = age;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Date getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Date createdAt) {
		this.createdAt = createdAt;
	}

	public Date getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Date updatedAt) {
		this.updatedAt = updatedAt;
	}

	public String getRequestId() {
		return requestId;
	}

	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}

	public String getOtp() {
		return otp;
	}

	public void setOtp(String otp) {
		this.otp = otp;
	}

	@Override
	public String toString() {
		return "User{" +
				"id=" + id +
				", name='" + name + '\'' +
				", email='" + email + '\'' +
				", phone='" + phone + '\'' +
				", dob='" + dob + '\'' +
				", age='" + age + '\'' +
				", address='" + address + '\'' +
				", status='" + status + '\'' +
				", createdAt=" + createdAt +
				", updatedAt=" + updatedAt +
				'}';
	}

}
