package com.EMS.ems;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Boots the application and establishes a consistent timezone for timestamps. */
@SpringBootApplication
public class EmployeeManagementSystemApplication {

	/** Starts Spring Boot after setting the JVM default timezone. */
	public static void main(String[] args) {
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
		SpringApplication.run(EmployeeManagementSystemApplication.class, args);
	}

}
