package com.example.demo.model;

public class User extends AuditTable  {
	private int id;
	private String name;
	private String dob;
	private int age;
	private String phone;
	private String address;

	public User() {
	}

	public User(String name, String dob, int age, String phone, String address) {
		this.name = name;
		this.dob = dob;
		this.age = age;
		this.phone = phone;
		this.address = address;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDob() {
		return dob;
	}

	public void setDob(String dob) {
		this.dob = dob;
	}

	public int getAge() {
		return age;
	}

	public void setAge(int age) {
		this.age = age;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public void setResultMessage(String resultMessage, ResultMessage resultMessage1) {
	}
}
