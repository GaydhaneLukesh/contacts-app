package com.bridgelabz.Contact_App.service.impl;

import com.bridgelabz.Contact_App.dto.ContactRequest;
import com.bridgelabz.Contact_App.dto.ContactResponse;
import com.bridgelabz.Contact_App.entity.Contact;
import com.bridgelabz.Contact_App.exception.ContactNotFoundException;
import com.bridgelabz.Contact_App.exception.DuplicateContactException;
import com.bridgelabz.Contact_App.mapper.ContactMapper;
import com.bridgelabz.Contact_App.repository.ContactRepository;
import com.bridgelabz.Contact_App.service.ContactService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContactServiceImpl implements ContactService {

    private final ContactRepository contactRepository;
    private final ContactMapper contactMapper;

    @Override
    public ContactResponse createContact(ContactRequest request) {
        log.info("Creating contact with email={}", request.getEmail());

        if(contactRepository.findByEmail(request.getEmail()).isPresent()){
            log.warn("Create failed - duplicate email={}", request.getEmail());
            throw new DuplicateContactException("Contact with email " + request.getEmail() + " already exists");
        }
        else if(contactRepository.findByPhone(request.getPhone()).isPresent()){
            log.warn("Create failed - duplicate phone={}", request.getPhone());
            throw new DuplicateContactException("Contact with phone " + request.getPhone() + " already exists");
        }

        Contact entity = contactMapper.toEntity(request);
        Contact savedContact = contactRepository.save(entity);
        log.info("Contact created successfully with id={}", savedContact.getContactId());
        return contactMapper.toResponse(savedContact);
    }

    @Override
    public ContactResponse getContactById(Long contactId) {
        log.debug("Fetching contact with id={}", contactId);
        Contact contact = contactRepository.findById(contactId)
                .orElseThrow(() -> {
                    log.warn("Contact not found with id={}", contactId);
                    return new ContactNotFoundException("Contact with id " + contactId + " does not exist");
                });
        return contactMapper.toResponse(contact);
    }

    @Override
    public List<ContactResponse> getAllContacts() {
        log.info("Fetching all contacts");
        List<ContactResponse> contacts = contactRepository.findAll()
                .stream()
                .map(contactMapper :: toResponse)
                .toList();
        log.info("Fetched {} contacts", contacts.size());
        return contacts;
    }

    @Override
    public ContactResponse updateContact(Long contactId, ContactRequest request) {
        log.info("Updating contact id={}", contactId);
        Contact existing = contactRepository.findById(contactId)
                .orElseThrow(() -> new ContactNotFoundException("Contact not found with id: " + contactId));

        Contact updatedContact = updateContactFields(existing, request);
        Contact updated = contactRepository.save(updatedContact);
        log.info("Contact id={} updated successfully", contactId);
        return contactMapper.toResponse(updated);
    }

    @Override
    public String deleteContact(Long contactId) {
        log.info("Deleting contact id={}", contactId);
        if(!contactRepository.existsById(contactId)){
            log.warn("Delete failed - contact not found id={}", contactId);
            throw new ContactNotFoundException("Contact with id " + contactId + " does not exist");
        }
        contactRepository.deleteById(contactId);
        log.info("Contact id={} deleted successfully", contactId);
        return "Contact with id " + contactId + " has been deleted";

    }

    @Override
//    @Transactional
    public ContactResponse patchContact(Long contactId, ContactRequest request) {
        log.info("Patching contact with id={}", contactId);
        Contact existing = contactRepository.findById(contactId)
                .orElseThrow(() -> new ContactNotFoundException("Contact not found with id: " + contactId));

        if (request.getFirstName() != null) existing.setFirstName(request.getFirstName());
        if (request.getLastName() != null) existing.setLastName(request.getLastName());
        if (request.getEmail() != null) {

            if (!request.getEmail().equals(existing.getEmail())
                    && contactRepository.existsByEmail(request.getEmail())) {
                throw new ContactNotFoundException("Contact with email " + request.getEmail() + " already exists");
            }
            existing.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) existing.setPhone(request.getPhone());
        if (request.getAddress() != null) existing.setAddress(request.getAddress());
        if (request.getCity() != null) existing.setCity(request.getCity());
        if (request.getState() != null) existing.setState(request.getState());
        if (request.getCountry() != null) existing.setCountry(request.getCountry());

        Contact updated = contactRepository.save(existing);
        log.info("Patched successfully with contact id={}", contactId);
        return contactMapper.toResponse(updated);
    }

    private Contact updateContactFields(Contact existing, ContactRequest request) {
        existing.setFirstName(request.getFirstName());
        existing.setLastName(request.getLastName());
        existing.setEmail(request.getEmail());
        existing.setPhone(request.getPhone());
        existing.setAddress(request.getAddress());
        existing.setCity(request.getCity());
        existing.setState(request.getState());
        existing.setCountry(request.getCountry());
        return existing;
    }


}

/*
        INFO = What normally happened
        WARN = Something unusual happened
        ERROR = Something failed
        DEBUG = Tell the developer more details
        TRACE = Tell the developer almost everything

 */
