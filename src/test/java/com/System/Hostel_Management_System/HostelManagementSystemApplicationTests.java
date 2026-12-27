package com.System.Hostel_Management_System;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@org.springframework.test.context.TestExecutionListeners({
    org.springframework.test.context.support.DependencyInjectionTestExecutionListener.class,
    org.springframework.test.context.transaction.TransactionalTestExecutionListener.class
})
@SpringBootTest(classes = com.HostelManagementSystem.HostelManagementSystemApplication.class)
class HostelManagementSystemApplicationTests {

	@Test
	void contextLoads() {
	}

}
