package com.EMS.ems;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class EmployeeManagementSystemApplication {

	public static void main(String[] args) {
		// PostgreSQL rejects the legacy Asia/Calcutta timezone ID sent by some
		// JVMs. Use the universally supported UTC ID before opening connections.
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
		SpringApplication.run(
				EmployeeManagementSystemApplication.class,
				args
		);
	}
}
