package com.bridgelabz.Contact_App.service;

import com.bridgelabz.Contact_App.dto.ContactRequest;
import com.bridgelabz.Contact_App.dto.ContactResponse;
import com.bridgelabz.Contact_App.entity.Contact;
import com.bridgelabz.Contact_App.exception.ContactNotFoundException;
import com.bridgelabz.Contact_App.exception.DuplicateContactException;
import com.bridgelabz.Contact_App.mapper.ContactMapper;
import com.bridgelabz.Contact_App.repository.ContactRepository;
import com.bridgelabz.Contact_App.service.impl.ContactServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContactServiceImplTest {

    @Mock
    private ContactRepository contactRepository;

    @Mock
    private ContactMapper contactMapper;

    @InjectMocks
    private ContactServiceImpl contactService;

    private ContactRequest request;
    private Contact contact;
    private ContactResponse response;

    @BeforeEach
    void setUp() {
        request = new ContactRequest(
                "Ravi", "Shah", "ravi@email.com", "9876543210",
                "123 MG Road", "Mumbai", "Maharashtra", "India"
        );

        contact = new Contact();
        contact.setContactId(1L);
        contact.setFirstName("Ravi");
        contact.setEmail("ravi@email.com");
        contact.setPhone("9876543210");

        response = ContactResponse.builder()
                .contactId(1L)
                .firstName("Ravi")
                .email("ravi@email.com")
                .build();
    }

    @Test
    void createContact_withValidData_savesAndReturnsResponse() {
        when(contactRepository.findByEmail("ravi@email.com"))
                .thenReturn(Optional.empty());

        when(contactRepository.findByPhone("9876543210"))
                .thenReturn(Optional.empty());
        when(contactMapper.toEntity(request)).thenReturn(contact);
        when(contactRepository.save(contact)).thenReturn(contact);
        when(contactMapper.toResponse(contact)).thenReturn(response);

        ContactResponse result = contactService.createContact(request);

        assertThat(result.getContactId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("ravi@email.com");
        verify(contactRepository, times(1)).save(contact);
    }

    @Test
    void createContact_withDuplicateEmail_throwsDuplicateContactException() {
        when(contactRepository.findByEmail("ravi@email.com"))
                .thenReturn(Optional.of(contact));

        assertThatThrownBy(() -> contactService.createContact(request))
                .isInstanceOf(DuplicateContactException.class)
                .hasMessageContaining("ravi@email.com");

        verify(contactRepository, never()).save(any());
    }

    @Test
    void createContact_withDuplicatePhone_throwsDuplicateContactException() {
//        when(contactRepository.existsByEmail("ravi@email.com")).thenReturn(false);
        when(contactRepository.findByEmail("ravi@email.com"))
                .thenReturn(Optional.empty());

//        when(contactRepository.existsByPhone("9876543210")).thenReturn(true);
        when(contactRepository.findByPhone("9876543210"))
                .thenReturn(Optional.of(contact));

        assertThatThrownBy(() -> contactService.createContact(request))
                .isInstanceOf(DuplicateContactException.class)
                .hasMessageContaining("9876543210");

        verify(contactRepository, never()).save(any());
    }

    @Test
    void getContactById_whenExists_returnsResponse() {
        when(contactRepository.findById(1L)).thenReturn(Optional.of(contact));
        when(contactMapper.toResponse(contact)).thenReturn(response);

        ContactResponse result = contactService.getContactById(1L);

        assertThat(result.getContactId()).isEqualTo(1L);
    }

    @Test
    void getContactById_whenNotFound_throwsContactNotFoundException() {
        when(contactRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> contactService.getContactById(999L))
                .isInstanceOf(ContactNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void getAllContacts_returnsMappedList() {
        when(contactRepository.findAll()).thenReturn(List.of(contact));
        when(contactMapper.toResponse(contact)).thenReturn(response);

        List<ContactResponse> result = contactService.getAllContacts();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEmail()).isEqualTo("ravi@email.com");
    }

    @Test
    void deleteContact_whenExists_deletesSuccessfully() {
        when(contactRepository.existsById(1L)).thenReturn(true);

        contactService.deleteContact(1L);

        verify(contactRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteContact_whenNotFound_throwsContactNotFoundException() {
        when(contactRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> contactService.deleteContact(999L))
                .isInstanceOf(ContactNotFoundException.class);

        verify(contactRepository, never()).deleteById(any());
    }
}