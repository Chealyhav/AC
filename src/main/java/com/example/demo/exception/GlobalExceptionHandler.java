package com.example.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.NoHandlerFoundException;

import com.example.demo.model.ResponseObjects;
import com.example.demo.model.ResultMessage;

@ControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(UserException.class)
	public ResponseEntity<ResultMessage> handleUserException(UserException ex) {
		ResultMessage response = new ResultMessage(ex.getMessage(), ex.getCode(), ex.getStatus());
		return ResponseEntity.status(Integer.parseInt(ex.getCode())).body(response);
	}

	@ExceptionHandler(NoHandlerFoundException.class)
	public ResponseEntity<ResultMessage> handleNoHandlerFoundException(NoHandlerFoundException ex) {
		ResultMessage response = new ResultMessage(
				"No handler found for " + ex.getHttpMethod() + " " + ex.getRequestURL(), "404", "NOT_FOUND");
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ResultMessage> handleIllegalArgumentException(IllegalArgumentException ex) {
		ResultMessage response = new ResultMessage(ex.getMessage(), "400", "BAD_REQUEST");
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ResultMessage> handleGenericException(Exception ex) {
		ResultMessage response = new ResultMessage("Internal server error", "500", "ERROR");
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	}
}