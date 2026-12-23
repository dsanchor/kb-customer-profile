package com.example.bank.customer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:customers-test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class CustomerApiTest {
    @Autowired MockMvc mvc;

    @Test
    void createsAndRetrievesCustomer() throws Exception {
        mvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON)
            .content("{\"id\":\"C100\",\"fullName\":\"Example Customer\",\"countryCode\":\"ES\",\"kycStatus\":\"VERIFIED\",\"riskLevel\":\"LOW\"}"))
            .andExpect(status().isCreated());
        mvc.perform(get("/api/v1/customers/C100")).andExpect(status().isOk())
            .andExpect(jsonPath("$.kycStatus").value("VERIFIED"));
    }
}
