package com.example.bankJunit.service;

import com.example.bankJunit.model.BankAccount;
import com.example.bankJunit.repository.BankRepository;

public class BankService {

    private BankRepository repository;

    public BankService(BankRepository repository) {
        this.repository = repository;
    }

    public void createAccount(String id, double balance) {
        repository.save(id, new BankAccount(balance));
    }

    public double getBalance(String id) {
        return repository.findById(id).getBalance();
    }

    public void deposit(String id, double amount) {
        BankAccount acc = repository.findById(id);
        acc.deposit(amount);
    }
}
