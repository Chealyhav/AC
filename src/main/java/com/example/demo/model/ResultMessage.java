package com.example.demo.model;



public class ResultMessage{
    private String message;
    private String code;
    private String status; // SUCCESS or ERROR or FAIL

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    public String getCode() {
        return code;
    }
    public void setCode(String code) {
        this.code = code;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
//    public T getData() {
//        return data;
//    }
//    public void setData(T data) {
//        this.data = data;
//    }
//    public ResultMessage(String message, String code, String status ) {
//        this.message = message;
//        this.code = code;
//        this.status = status;
////        this.data = data;
//    }
////    
//
	public ResultMessage(String message, String code, String status, String data) {
		System.out.println("One obj created with ResultMessage default constructor");		
	}
	
	
	
	public ResultMessage(String message, String code, String status) {
		super();
		System.out.println("One obj created with ResultMessage fields constructor");		
		this.message = message;
		this.code = code;
		this.status = status;
	}

	@Override
	public String toString() {
		return "ResultMessage [message=" + message + ", code=" + code + ", status=" + status + "]";
	}

//	public static void main(String[] args) {
////		ResultMessage ss = generateDefaultErrorMessage();
////
////		System.out.println(ss);
////
////
////		ResponseObject tt = new ResponseObject();
////		tt.setStatus("SUCCESS");
////		tt.setCode("0");
////		tt.setMessage("Successfully created");
////		tt.setData("Token123");
////		System.out.println(tt);
//	}


	public static ResultMessage generateDefaultErrorMessage() {
//		ResultMessage error = new ResultMessage();
//		error.setCode("123");
//		error.setStatus("ERROR");
//		error.setMessage("Please contact admin.");
//		
//		
//		ResultMessage error = new ResultMessage("ERROR","123","Please contact admin");
//		
//		return error;
		
		

		return new ResultMessage("ERROR","123","Please contact admin");
	}

}
