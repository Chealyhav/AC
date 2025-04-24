package com.example.demo.model;

public class ResponseObjects<T> extends ResultMessage {
    private T object;

    public ResponseObjects(String message, String code, String status, T object) {
        super(message, code, status);
        this.object = object;
    }

	public <T> ResponseObjects(String message, int code, String status, T object) {
		super(message, String.valueOf(code), status );
	}



	public static class Builder<T> {
		private String message;
		private int code;
        private String status;
        private T object;

		public Builder<T> message(String message) {
			this.message = message;
			return this;
		}

		public Builder<T> code(int code) {
            this.code = code;
            return this;
        }

		public Builder<T> status(String status) {
			this.status = status;
			return this;
		}

		public Builder<T> object(T object) {
			this.object = object;
			return this;
		}

		public ResponseObjects<T> build() {
			return new ResponseObjects<>(message, code, status, object);
		}
	}

	public static <T> Builder<T> builder() {
		return new Builder<>();
	}

	@Override
	public String toString() {
		return "ResponseObject [object=" + object + ", status=" + getStatus() + ", code=" + getCode() + ", message=" + getMessage() + "]";
	}

	public T getobject() {
        return object;
    }

    public void setobject(T object) {
        this.object = object;
    }

}
