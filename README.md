# 🏦 bankJunit — Unit Testing with JUnit 5 & Mockito

A Spring Boot project that demonstrates **unit testing** best practices using **JUnit 5** and **Mockito**. The domain is a simple bank account system, purposely kept minimal so the focus stays on the testing concepts.

---

## 📌 What This Project Covers

| Concept | Description |
|---|---|
| **JUnit 5 (`@Test`)** | Writing and running unit tests for individual classes |
| **Assertions** | Verifying expected outcomes with `assertEquals`, `assertThrows` |
| **Exception Testing** | Asserting that methods throw the right exceptions under invalid input |
| **Mockito Mocking** | Creating fake dependencies to isolate the class under test |
| **Stubbing (`when...thenReturn`)** | Controlling mock behaviour without a real database |
| **Dependency Injection** | Injecting mocks via constructor for clean, testable design |

---

## 🗂️ Project Structure

```
bankJunit/
├── src/
│   ├── main/java/com/example/bankJunit/
│   │   ├── BankJunitApplication.java      # Spring Boot entry point
│   │   ├── model/
│   │   │   └── BankAccount.java           # Core domain model
│   │   ├── repository/
│   │   │   └── BankRepository.java        # In-memory data store
│   │   └── service/
│   │       └── BankService.java           # Business logic layer
│   └── test/java/com/example/bankJunit/
│       ├── model/
│       │   └── BankAccountTest.java       # Tests for BankAccount
│       ├── repository/
│       │   └── BankRepositoryTest.java    # (placeholder)
│       └── service/
│           └── BankServiceTest.java       # Tests using Mockito
└── pom.xml
```

---

## 🔑 Core Classes

### 1. `BankAccount.java` — The Domain Model

The entity being tested. It holds a `balance` and exposes `deposit` / `withdraw` operations. Both operations include input validation that throws `IllegalArgumentException` on bad input.

```java
public class BankAccount {

    private double balance;

    public BankAccount(double balance) {
        this.balance = balance;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Invalid amount");
        }
        balance += amount;
    }

    public void withdraw(double amount) {
        if (amount > balance) {
            throw new IllegalArgumentException("Insufficient balance");
        }
        balance -= amount;
    }

    public double getBalance() { return balance; }
}
```

> **Why validate here?** Keeping validation inside the model ensures the rule is enforced no matter which service or controller calls the method.

---

### 2. `BankRepository.java` — In-Memory Store

A simple `HashMap`-backed store. Using a plain class (rather than a Spring Data interface) makes it easy to **mock** in tests without any database setup.

```java
public class BankRepository {

    private Map<String, BankAccount> db = new HashMap<>();

    public void save(String id, BankAccount account) {
        db.put(id, account);
    }

    public BankAccount findById(String id) {
        return db.get(id);
    }
}
```

---

### 3. `BankService.java` — Business Logic

Coordinates between the model and the repository. The repository is **injected via the constructor**, which is the key design choice that makes mocking straightforward in tests.

```java
public class BankService {

    private BankRepository repository;

    public BankService(BankRepository repository) {   // ← constructor injection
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
```

---

## 🧪 Test Classes

### `BankAccountTest.java` — Pure Unit Tests

Tests the model in complete isolation — no Spring context, no mocks, no I/O.

```java
public class BankAccountTest {

    @Test
    void testDeposit() {
        BankAccount account = new BankAccount(100);
        account.deposit(50);
        assertEquals(150, account.getBalance());   // ✅ balance increased
    }

    @Test
    void testWithDraw() {
        BankAccount account = new BankAccount(200);
        account.withdraw(50);
        assertEquals(150, account.getBalance());   // ✅ balance decreased
    }

    @Test
    void testWithdrawException() {
        BankAccount account = new BankAccount(100);
        assertThrows(IllegalArgumentException.class, () -> {
            account.withdraw(200);                 // ✅ amount > balance → exception
        });
    }
}
```

**Key Assertions Used**

| Assertion | Purpose |
|---|---|
| `assertEquals(expected, actual)` | Verify a computed value matches the expected value |
| `assertThrows(ExceptionType, lambda)` | Confirm that a specific exception is thrown |

---

### `BankServiceTest.java` — Tests with Mockito

Tests the service layer **without** a real `BankRepository`. Mockito creates a fake repository and controls what it returns.

```java
public class BankServiceTest {

    @Test
    void testGetBalance() {

        // 1️⃣ Create a mock — a fake BankRepository with no real logic
        BankRepository repo = mock(BankRepository.class);

        // 2️⃣ Define behaviour — when findById("1") is called, return an account with ₹500
        when(repo.findById("1")).thenReturn(new BankAccount(500));

        // 3️⃣ Inject the mock into the service
        BankService service = new BankService(repo);

        double balance = service.getBalance("1");
        assertEquals(500, balance);               // ✅ service returned the mocked value
    }
}
```

**The Three Mockito Steps**

```
mock()          →  Create a fake object
when().then()   →  Define what the fake returns for a given input
inject          →  Pass the fake into the class you are testing
```

> **Why mock?** The service test should only fail if there is a bug in `BankService`, not because the repository or database has a problem. Mocking isolates the failure domain.

---

## ⚙️ Tech Stack

| Technology | Version | Role |
|---|---|---|
| Java | 21 | Language |
| Spring Boot | 4.0.6 | Application framework |
| JUnit 5 | (via Spring Boot test) | Test runner & assertions |
| Mockito | (via Spring Boot test) | Mocking framework |
| Maven | — | Build & dependency management |

---

## 🚀 Running the Tests

```bash
# Run all tests
./mvnw test

# Run a specific test class
./mvnw test -Dtest=BankAccountTest

# Run a specific test method
./mvnw test -Dtest=BankAccountTest#testDeposit
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

---

## 💡 Key Takeaways

1. **Test each layer independently** — model tests, service tests, and repository tests are kept in separate classes.
2. **Constructor injection** makes classes testable without a Spring container.
3. **`assertThrows`** is the clean JUnit 5 way to verify that your validation logic raises the correct exception.
4. **Mockito stubs** let you define exactly what a dependency returns, giving you full control over test scenarios without needing a database or external service.
