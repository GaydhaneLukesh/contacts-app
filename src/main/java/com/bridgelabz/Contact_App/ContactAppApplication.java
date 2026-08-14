package com.bridgelabz.Contact_App;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication
public class ContactAppApplication {

	public static void main(String[] args) {
		log.info("http://localhost:8080/swagger-ui.html");
		SpringApplication.run(ContactAppApplication.class, args);
	}

}
