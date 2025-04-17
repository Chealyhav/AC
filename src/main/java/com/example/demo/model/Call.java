package com.example.demo.model;

import org.springframework.beans.factory.annotation.Autowired;

public class Call extends SubClass{

	private  String Address;

	public String getAddress() {
		return Address;
	}

	public void setAddress(String address) {
		Address = address;
	}

	public Call(String address) {
		super();
		Address = address;
	}
	
	
	

	
}
