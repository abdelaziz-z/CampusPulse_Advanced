package com.campuspulse.exception;

/**
 * Thrown when a rule of the website is broken, e.g. "This event is full".
 * Controllers catch it and show the message to the user.
 */
public class BusinessException extends RuntimeException {

	public BusinessException(String message) {
		super(message);
	}
}
