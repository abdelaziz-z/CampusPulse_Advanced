package com.campuspulse.validation;

import com.campuspulse.dto.EventForm;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/** The code that runs for @EndAfterStart. */
public class EndAfterStartValidator implements ConstraintValidator<EndAfterStart, EventForm> {

	@Override
	public boolean isValid(EventForm form, ConstraintValidatorContext context) {
		if (form.getStartTime() == null || form.getEndTime() == null) {
			return true; // @NotNull on the fields already reports missing times
		}
		if (form.getEndTime().isAfter(form.getStartTime())) {
			return true;
		}
		// Attach the error to the endTime field so it shows under that input
		context.disableDefaultConstraintViolation();
		context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
				.addPropertyNode("endTime")
				.addConstraintViolation();
		return false;
	}
}
