package com.example.bankJunit.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.example.bankJunit.model.BankAccount;
import com.example.bankJunit.repository.BankRepository;

public class BankServiceTest {

    @Test
    void testGetBalance() {

        // create mock
        BankRepository repo = mock(BankRepository.class);

        // define behaviour
        when(repo.findById("1")).thenReturn(new BankAccount(500));

        // inject mock
        BankService service = new BankService(repo);
        double balance = service.getBalance("1");
        assertEquals(500, balance);
    }

}
