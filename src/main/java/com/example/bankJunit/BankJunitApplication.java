package com.example.bankJunit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BankJunitApplication {

	public static void main(String[] args) {
		System.out.println("Mini banking app running...");
		SpringApplication.run(BankJunitApplication.class, args);
	}

}
