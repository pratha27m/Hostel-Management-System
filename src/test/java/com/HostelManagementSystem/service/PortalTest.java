package com.HostelManagementSystem.service;

import com.HostelManagementSystem.dto.ModuleRequests.CreateFee;
import com.HostelManagementSystem.dto.StudentRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;
import org.springframework.test.context.transaction.TransactionalTestExecutionListener;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@TestExecutionListeners({DependencyInjectionTestExecutionListener.class, TransactionalTestExecutionListener.class})
@Transactional
class PortalTest {
    @Autowired WebApplicationContext context;
    @Autowired StudentService students;
    @Autowired FeeService fees;

    @Test
    void frontendAssetsAreServed() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        for (String path : new String[]{"/index.html", "/app.css", "/app.js"}) {
            mvc.perform(get(path)).andExpect(status().isOk());
        }
    }

    @Test
    void portalViewsRespond() throws Exception {
        int id = students.addStudent(new StudentRequest("Portal Student", "portal@example.com")).getId();
        fees.create(new CreateFee(id, LocalDate.of(2026, 1, 1), new BigDecimal("500.00")));
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        mvc.perform(get("/api/admin/dashboard")).andExpect(status().isOk());
        for (String path : new String[]{"profile", "fees", "payments", "maintenance", "leaves", "room-history"}) {
            mvc.perform(get("/api/student/" + id + "/" + path)).andExpect(status().isOk());
        }
    }
    @Test
    void adminProfileLifecycle() throws Exception {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        var created = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/admin/profiles")
                .contentType("application/json")
                .content("{\"fullName\":\"Amit Sharma\",\"email\":\"amit@example.com\",\"department\":\"Hostel\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        assertTrue(created.contains("Amit Sharma"));
    }
}
