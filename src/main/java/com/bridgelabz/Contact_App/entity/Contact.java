package com.bridgelabz.Contact_App.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
//@IdClass(ContactId.class)
@Table(name = "contacts")
public class Contact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "contact_id")
    private Long contactId;

//    @EmbeddedId
//    private ContactId id;

//    @Id
//    private Long userId;
//
//    @Id
//    private Long contactId;


    @Column(name = "contact_firstname", nullable = false, length = 50)
    private String firstName;

    @Column(name = "contact_lastname", nullable = false, length = 50)
    private String lastName;

    @Column(name = "contact_email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "contact_phone", nullable = false, unique = true, length = 15)
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Phone must be a valid 10-digit Indian mobile number")
    private String phone;

    @Column(name = "contact_address", nullable = false, length = 150)
    private String address;

    @Column(name = "contact_city", nullable = false, length = 50)
    private String city;

    @Column(name = "contact_state", nullable = false, length = 50)
    private String state;

    @Column(name = "contact_country", nullable = false, length = 50)
    private String country;

    @Column(name = "contact_createdAt", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "contact_updatedAt")      //, updatable = true
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

}

// Approach 1

//@Embeddable
//@Setter
//@Getter
//@AllArgsConstructor
//@NoArgsConstructor
//class ContactId implements Serializable {
//
//    private Long userId;
//    private Long contactId;
//
//    @Override
//    public boolean equals(Object o) {
//        if (o == null || getClass() != o.getClass()) return false;
//        ContactId contactId1 = (ContactId) o;
//        return Objects.equals(userId, contactId1.userId) && Objects.equals(contactId, contactId1.contactId);
//    }
//
//    @Override
//    public int hashCode() {
//        return Objects.hash(userId, contactId);
//    }
//}

//{
//        "id": {
//        "userId": 101,
//        "contactId": 1
//        },
//        "name": "Rahul",
//        "email": "rahul@gmail.com",
//        "phone": "9876543210"
//        }



//Approach 2

//@Setter
//@Getter
//@AllArgsConstructor
//@NoArgsConstructor
//class ContactId implements Serializable {
//
//    private Long userId;
//    private Long contactId;
//
//    @Override
//    public boolean equals(Object o) {
//        if (o == null || getClass() != o.getClass()) return false;
//        ContactId contactId1 = (ContactId) o;
//        return Objects.equals(userId, contactId1.userId) && Objects.equals(contactId, contactId1.contactId);
//    }
//
//    @Override
//    public int hashCode() {
//        return Objects.hash(userId, contactId);
//    }
//}

//{
//        "userId": 101,
//        "contactId": 1,
//        "name": "Rahul",
//        "email": "rahul@gmail.com"
//        }

