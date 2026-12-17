package com.campuspulse.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Our own validation annotation. Put it on a class that has startTime and endTime;
 * it fails when the end time is not after the start time.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = EndAfterStartValidator.class)
public @interface EndAfterStart {

	String message() default "The end time must be after the start time.";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};
}
