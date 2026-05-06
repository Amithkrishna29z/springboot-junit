package com.example.bankJunit.repository;

import java.util.HashMap;
import java.util.Map;

import com.example.bankJunit.model.BankAccount;

public class BankRepository {

    private Map<String, BankAccount> db = new HashMap<>();

    public void save(String id, BankAccount account) {
        db.put(id, account);
    }

    public BankAccount findById(String id) {
        return db.get(id);
    }
}
