package com.training.demo.exception;

import java.time.Instant;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ApiError {
	
	  private Instant timestamp;
	    private int status;
	    private String error;
	    private String errorCode;
	    private String message;
	    private String path;
	    private Map<String, String> fieldErrors;
	

}
