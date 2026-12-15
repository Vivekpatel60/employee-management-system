package com.EMS.ems;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.TimeZone;

@SpringBootApplication
public class EmployeeManagementSystemApplication {

	public static void main(String[] args) {
		// PostgreSQL rejects the legacy Asia/Calcutta zone name sent by some JDKs.
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
		SpringApplication.run(
				EmployeeManagementSystemApplication.class,
				args
		);
	}
}
