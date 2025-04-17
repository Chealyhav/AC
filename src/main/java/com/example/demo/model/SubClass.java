package com.example.demo.model;

public class SubClass extends MainClass {

	private String Age;

	public String getAge() {
		return Age;
	}

	public void setAge(String age) {
		Age = age;
	}

	@Override
	public String toString() {
		return "SubClass [Age=" + Age + "\n"
				+ ",getAge()=" + getAge() + ", getName()=" + getName() + ", getDOB()=" + getDOB()
				+ ", getClass()=" + getClass() + ", hashCode()=" + hashCode() + ", toString()=" + super.toString()
				+ "]";
	}

}
