package com.bridgelabz.Contact_App.controller;

import com.bridgelabz.Contact_App.dto.ContactRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ContactControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void createContact_withValidData_returns201() throws Exception {
        ContactRequest request = new ContactRequest(
                "Neha", "Kapoor", "neha.integration@email.com", "9988776655",
                "45 Park Street", "Pune", "Maharashtra", "India"
        );

        mockMvc.perform(post("/api/v1/contacts/create")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.contactId", notNullValue()))
                .andExpect(jsonPath("$.firstName", is("Neha")))
                .andExpect(jsonPath("$.email", is("neha.integration@email.com")));
    }

    @Test
    void createContact_withBlankFirstName_returns400WithFieldError() throws Exception {
        ContactRequest request = new ContactRequest(
                "", "Kapoor", "invalid-email", "abc",
                "45 Park Street", "Pune", "Maharashtra", "India"
        );

        mockMvc.perform(post("/api/v1/contacts/create")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors", hasSize(greaterThanOrEqualTo(3))))
                .andExpect(jsonPath("$.fieldErrors[*].field",
                        hasItems("firstName", "email", "phone")));
    }

    @Test
    void createContact_withDuplicateEmail_returns409() throws Exception {
        ContactRequest request = new ContactRequest(
                "Dup", "Test", "dup.integration@email.com", "9111122223",
                "1 Test Road", "Delhi", "Delhi", "India"
        );

        // First creation succeeds
        mockMvc.perform(post("/api/v1/contacts/create")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        // Second identical email fails with 409, not 500 -- proves Step 8's handler works
        mockMvc.perform(post("/api/v1/contacts/create")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("dup.integration@email.com")));
    }

    @Test
    void getContact_withNonExistentId_returns404WithCleanErrorBody() throws Exception {
        mockMvc.perform(get("/api/v1/contacts/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", containsString("999999")));
    }

    @Test
    void patchContact_withOnlyPhoneField_updatesOnlyThatField() throws Exception {
        // Create first
        ContactRequest createRequest = new ContactRequest(
                "Patch", "Test", "patch.test@email.com", "9222233334",
                "2 Test Lane", "Chennai", "Tamil Nadu", "India"
        );
        String createResponse = mockMvc.perform(post("/api/v1/contacts/create")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(createResponse).get("contactId").asLong();

        // Patch with ONLY phone
        String patchBody = "{ \"phone\": \"9555566667\" }";

        mockMvc.perform(patch("/api/v1/contacts/" + id)
                        .contentType("application/json")
                        .content(patchBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone", is("9555566667")))
                .andExpect(jsonPath("$.firstName", is("Patch")));   // unchanged -- proves partial-update logic
    }

    @Test
    void deleteContact_removesItAndSubsequentGetReturns404() throws Exception {

        ContactRequest request = new ContactRequest(
                "Delete", "Me",
                "delete.me@email.com",
                "9333344445",
                "3 Test Ave",
                "Kolkata",
                "West Bengal",
                "India"
        );

        String createResponse = mockMvc.perform(
                        post("/api/v1/contacts/create")
                                .contentType("application/json")
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = objectMapper.readTree(createResponse)
                .get("contactId")
                .asLong();

        mockMvc.perform(delete("/api/v1/contacts/" + id))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Contact with id " + id + " has been deleted"
                ));

        mockMvc.perform(get("/api/v1/contacts/" + id))
                .andExpect(status().isNotFound());
    }
}