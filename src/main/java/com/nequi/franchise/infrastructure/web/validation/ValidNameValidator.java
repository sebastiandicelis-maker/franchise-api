package com.nequi.franchise.infrastructure.web.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class ValidNameValidator implements ConstraintValidator<ValidName, String> {
	
	private static final Pattern VALID_NAME_PATTERN = Pattern.compile("^[a-zA-Z0-9\\s\\-_.,&'()]+$");
	
	@Override
	public void initialize(ValidName constraintAnnotation) {
		// No initialization needed
	}
	
	@Override
	public boolean isValid(String value, ConstraintValidatorContext context) {
		if (value == null || value.trim().isEmpty()) {
			return false;
		}
		
		String trimmedValue = value.trim();
		
		// Check length (reasonable limits)
		if (trimmedValue.length() < 1 || trimmedValue.length() > 100) {
			return false;
		}
		
		// Check pattern
		if (!VALID_NAME_PATTERN.matcher(trimmedValue).matches()) {
			return false;
		}
		
		// Check for consecutive spaces
		if (trimmedValue.contains("  ")) {
			return false;
		}
		
		return true;
	}
}
