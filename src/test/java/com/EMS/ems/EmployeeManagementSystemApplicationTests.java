package com.EMS.ems;

<<<<<<< HEAD
import com.EMS.ems.entity.Employee;
import com.EMS.ems.entity.SystemConfiguration;
import com.EMS.ems.repository.EmployeeRepository;
import com.EMS.ems.repository.SystemConfigurationRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EmployeeManagementSystemApplicationTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private SystemConfigurationRepository configurationRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @BeforeEach
    void resetDatabase() {
        employeeRepository.deleteAll();
        configurationRepository.save(new SystemConfiguration(1L, false));
    }

    @Test
    void setupAndEmployeeLifecycleWorksWithoutTestingLoginLogic() throws Exception {
        String setupResponse = mockMvc.perform(post("/api/setup/superuser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"root_user","password":"StrongPass123!"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        assertThat(JsonPath.<String>read(setupResponse, "$.username"))
                .isEqualTo("root_user");

        mockMvc.perform(post("/api/setup/superuser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"second_root","password":"StrongPass123!"}
                                """))
                .andExpect(status().isBadRequest());

        String employeeJson = """
                {"username":"employee_one","firstName":"Alex","lastName":"Employee",
                 "email":"alex@example.com","phone":"9876543210",
                 "password":"EmployeePass123!","role":"EMPLOYEE"}
                """;
        String created = mockMvc.perform(post("/api/employees")
                        .with(user("root_user").roles("SUPERUSER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long employeeId = JsonPath.<Number>read(created, "$.data.id").longValue();
        Map<String, Object> employee = JsonPath.<Map<String, Object>>read(created, "$.data");
        assertThat(employee.get("role")).isEqualTo("EMPLOYEE");
        assertThat(employee).doesNotContainKeys("password", "passwordHash");

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().is4xxClientError());

        mockMvc.perform(get("/api/employees/{id}", employeeId)
                        .with(user("root_user").roles("SUPERUSER")))
                .andExpect(status().isOk());

        Employee saved = employeeRepository.findByUsernameIgnoreCase("employee_one")
                .orElseThrow();
        assertThat(saved.getPasswordHash()).isNotEqualTo("EmployeePass123!");
        assertThat(passwordEncoder.matches("EmployeePass123!", saved.getPasswordHash())).isTrue();
    }

    @Test
    void invalidSetupInputIsRejected() throws Exception {
        mockMvc.perform(post("/api/setup/superuser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"bad","password":"short"}
                                """))
                .andExpect(status().isBadRequest());

    }
=======
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class EmployeeManagementSystemApplicationTests {

	@Test
	void contextLoads() {
	}

>>>>>>> origin/main
}
