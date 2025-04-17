package com.example.demo.model;

public class MainClass {

	@Override
	public String toString() {
		return "MainClass [Name=" + Name + ", DOB=" + DOB + ", getClass()=" + getClass() + ", hashCode()=" + hashCode()
				+ ", toString()=" + super.toString() + "]";
	}


	private String Name;
	private String DOB;
	

	public String getName() {
		return Name;
	}



	public void setName(String name) {
		Name = name;
	}


	public String getDOB() {
		return DOB;
	}


	public void setDOB(String dOB) {
		DOB = dOB;
	}


	public static void main(String[] arg) {

		SubClass ss = new SubClass();
		ss.setName("lyhav");
		ss.setAge("23");
		ss.setDOB("sss");
		System.out.println("dsds"+ss);

	}
	
	

}
