package com.example.demo.model;

public class ResponseObject<T>  extends ResultMessage{

	private T Object;

	public ResponseObject(String message, String code, String status,T object) {
		super(message, code, status );
		this.Object = object;
	}


	@Override
	public String toString() {
		return "ResponseObject [data=" + Object + ", toString()=" + super.toString() + "]";
	}

	public T getObject() {
		return Object;
	}


	public void setObject(T object) {
		Object = object;
	}



}
//	package com.example.demo.model;
//
//	public class ResponseObject extends ResultMessage {
//
//		private String Object;
//
//		public String getData() {
//			return Object;
//		}
//
//		public void setData(String data) {
//			this.Object = data;
//		}
//
//		@Override
//		public String toString() {
//			return "ResponseObject [data=" + Object + ", toString()=" + super.toString() + "]";
//		}
//
//	}
