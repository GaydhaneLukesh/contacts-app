package com.bridgelabz.Contact_App.controller;

import com.bridgelabz.Contact_App.dto.ContactRequest;
import com.bridgelabz.Contact_App.dto.ContactResponse;
import com.bridgelabz.Contact_App.exception.ErrorResponse;
import com.bridgelabz.Contact_App.service.ContactService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/contacts")
@RequiredArgsConstructor
@Tag(name = "Contacts", description = "Endpoints for managing contact records")
public class ContactController {

    private final ContactService contactService;

    @Operation(summary = "Create a new contact",
            description = "Creates a contact after validating fields and checking email/phone uniqueness")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Contact created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Email or phone already exists",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/create")
    public ResponseEntity<ContactResponse> addContact(@Valid @RequestBody ContactRequest request) {
        return new ResponseEntity<>(contactService.createContact(request), HttpStatus.CREATED);
    }

    @Operation(summary = "Get a contact by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contact found"),
            @ApiResponse(responseCode = "404", description = "Contact not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{contactId}")
    public ResponseEntity<ContactResponse> getContactById(@PathVariable Long contactId) {
        return new ResponseEntity<>(contactService.getContactById(contactId), HttpStatus.OK);
    }

    @Operation(summary = "Get all contacts")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contacts found"),
            @ApiResponse(responseCode = "404", description = "Contacts are empty",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<List<ContactResponse>> getAllContacts() {
        return new ResponseEntity<>(contactService.getAllContacts(),  HttpStatus.OK);
    }

    @Operation(summary = "Replace a contact entirely (all fields required)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contact updated"),
            @ApiResponse(responseCode = "404", description = "Contact not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{contactId}")
    public ResponseEntity<ContactResponse> updateContact(
            @PathVariable Long contactId,
            @Valid @RequestBody ContactRequest request) {
        return new ResponseEntity<>(contactService.updateContact(contactId, request), HttpStatus.OK);
    }

    @Operation(summary = "Delete a contact")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contact deleted"),
            @ApiResponse(responseCode = "404", description = "Contact not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{contactId}")
    public ResponseEntity<String> deleteContact(@PathVariable Long contactId) {
        return new ResponseEntity<>(contactService.deleteContact(contactId), HttpStatus.OK);
    }

    @PatchMapping("/{contactId}")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Contact updated"),
            @ApiResponse(responseCode = "404", description = "Contact not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @Operation(summary = "Partially update a contact (only send fields you want to change)")
    public ResponseEntity<ContactResponse> patchContact(
            @PathVariable Long contactId,
            @RequestBody ContactRequest request) {
        return new ResponseEntity<>(contactService.patchContact(contactId, request), HttpStatus.OK);

    }
}
