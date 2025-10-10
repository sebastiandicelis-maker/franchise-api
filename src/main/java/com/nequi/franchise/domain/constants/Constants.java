package com.nequi.franchise.domain.constants;

public class Constants {
	
	// Validation constants
	public static final int MIN_NAME_LENGTH = 1;
	public static final int MAX_NAME_LENGTH = 100;
	public static final int MIN_STOCK_VALUE = 0;
	public static final int MAX_STOCK_VALUE = 999999;
	
	// Default values
	public static final String DEFAULT_FRANCHISE_NAME = "Unnamed Franchise";
	public static final String DEFAULT_BRANCH_NAME = "Unnamed Branch";
	public static final String DEFAULT_PRODUCT_NAME = "Unnamed Product";
	public static final int DEFAULT_STOCK_VALUE = 0;
	
	// Error messages
	public static final String EMPTY_NAME_MESSAGE = "Name cannot be empty";
	public static final String INVALID_NAME_MESSAGE = "Name must be between 1 and 100 characters";
	public static final String INVALID_STOCK_MESSAGE = "Stock must be between 0 and 999999";
	public static final String NEGATIVE_STOCK_MESSAGE = "Stock cannot be negative";
	
	private Constants() {
		// Utility class
	}
}
