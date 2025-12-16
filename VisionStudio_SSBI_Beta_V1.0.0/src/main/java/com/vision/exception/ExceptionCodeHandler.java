package com.vision.exception;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.vision.util.Constants;

@Component
public class ExceptionCodeHandler{
	@Autowired
	static ExceptionCode exceptionCode;
	
	@ExceptionHandler(Exception.class)
	public static ExceptionCode createErrorExceptionCode(Exception ex){
		exceptionCode.setErrorCode(Constants.ERRONEOUS_OPERATION);
		exceptionCode.setErrorMsg(ex.getMessage());
		return exceptionCode;
	}
	@ExceptionHandler(Exception.class)
	public static ExceptionCode createNoRecordsException() {
	    exceptionCode.setErrorCode(Constants.NO_RECORDS_FOUND);
	    exceptionCode.setErrorMsg("No Records Found");
	    return exceptionCode;
	}
	public static boolean isSuccessfulOperation(ExceptionCode exceptionCode, Class<?> expectedType) {
	    Object response = exceptionCode.getResponse();
	    if (exceptionCode.getErrorCode() != Constants.SUCCESSFUL_OPERATION) {
	        return false;
	    }
	    if (expectedType.isInstance(response)) {
	        return true;
	    }
	    // Handle specific cases if needed
	    if (response instanceof List) {
	        return List.class.isAssignableFrom(expectedType);
	    } else if (response instanceof Map) {
	        return Map.class.isAssignableFrom(expectedType);
	    } else if (response instanceof String) {
	        return String.class.isAssignableFrom(expectedType);
	    } else if (response instanceof Class) {
	        return Class.class.isAssignableFrom(expectedType);
	    } else if (response instanceof Number) {
	        return Class.class.isAssignableFrom(expectedType);
	    }
	    return false;
	}
}