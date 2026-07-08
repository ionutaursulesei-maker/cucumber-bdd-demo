package com.ionut.bdd.api;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory mock of a banking backend.
 *
 * In a real project this would be replaced with REST Assured calls to a real
 * API (REST endpoints). For the purpose of this demo the mock allows the
 * Cucumber scenarios to run end-to-end without external dependencies.
 *
 * The contract (method names, return shapes) is intentionally close to what a
 * real API response would look like, so swapping it for REST Assured later
 * would be straightforward.
 */
public class BankingMockApi {

    // --- Domain "tables" (in-memory) ---
    private final Map<String, Account> accounts = new ConcurrentHashMap<>();
    private final Map<String, String> users = new ConcurrentHashMap<>(); // username -> password
    private final Map<String, List<Beneficiary>> beneficiaries = new ConcurrentHashMap<>();
    private final List<AuditEntry> auditLog = Collections.synchronizedList(new ArrayList<>());
    private final List<Notification> notifications = Collections.synchronizedList(new ArrayList<>());
    private final List<LedgerEntry> ledger = Collections.synchronizedList(new ArrayList<>());

    private final BigDecimal TRANSFER_FEE = new BigDecimal("1.00");

    public BankingMockApi() {
        // Seed default users (the platform "always available")
        users.put("ionut", "valid123");
        users.put("anamaria", "valid456");
    }

    // ---------- Setup helpers (called by Background steps) ----------

    public void resetState() {
        accounts.clear();
        beneficiaries.clear();
        auditLog.clear();
        notifications.clear();
        ledger.clear();
    }

    public void seedAccount(String accountId, String owner, BigDecimal balance, String currency) {
        accounts.put(accountId, new Account(accountId, owner, balance, currency));
    }

    // ---------- Authentication ----------

    public LoginResponse login(String username, String password) {
        if (username == null || username.isBlank()) {
            return new LoginResponse(400, false, "Username is required", null);
        }
        if (password == null || password.isBlank()) {
            return new LoginResponse(400, false, "Password is required", null);
        }
        String expected = users.get(username);
        if (expected == null || !expected.equals(password)) {
            return new LoginResponse(401, false, "Invalid credentials", null);
        }
        String token = "token-" + UUID.randomUUID();
        return new LoginResponse(200, true, "OK", token);
    }

    // ---------- Account operations ----------

    public BalanceResponse getBalance(String accountId) {
        Account acc = accounts.get(accountId);
        if (acc == null) {
            return new BalanceResponse(404, null, null);
        }
        return new BalanceResponse(200, acc.balance, acc.currency);
    }

    // ---------- Beneficiary management ----------

    public BeneficiaryResponse addBeneficiary(String owner, String name, String accountId, String bank) {
        Beneficiary b = new Beneficiary(name, accountId, bank);
        beneficiaries.computeIfAbsent(owner, k -> new ArrayList<>()).add(b);
        return new BeneficiaryResponse(201, true, b);
    }

    // ---------- Transfer ----------

    public TransferResponse transfer(String fromAccount, String toAccount,
                                     BigDecimal amount, String description, String owner) {
        Account from = accounts.get(fromAccount);
        Account to = accounts.get(toAccount);

        if (from == null || to == null) {
            return new TransferResponse(404, "ACCOUNT_NOT_FOUND", null);
        }

        BigDecimal totalDebit = amount.add(TRANSFER_FEE);
        if (from.balance.compareTo(totalDebit) < 0) {
            return new TransferResponse(400, "INSUFFICIENT_FUNDS", null);
        }

        // Atomically debit source + credit destination (best-effort in-memory)
        synchronized (this) {
            from.balance = from.balance.subtract(totalDebit).setScale(2, RoundingMode.HALF_UP);
            to.balance   = to.balance.add(amount).setScale(2, RoundingMode.HALF_UP);
        }

        String txId = "TX-" + UUID.randomUUID();

        // Record ledger lines: the transfer itself + the fee as a separate line
        ledger.add(new LedgerEntry(txId, fromAccount, "TRANSFER_OUT", amount));
        ledger.add(new LedgerEntry(txId, fromAccount, "FEE", TRANSFER_FEE));
        ledger.add(new LedgerEntry(txId, toAccount, "TRANSFER_IN", amount));

        auditLog.add(new AuditEntry(txId, "TRANSFER_OUT", fromAccount, toAccount,
                amount, TRANSFER_FEE, description, Instant.now()));

        notifications.add(new Notification(owner, "TRANSFER_CONFIRMATION",
                "Transfer of " + amount + " EUR to " + toAccount + " completed", Instant.now()));

        return new TransferResponse(200, "COMPLETED", txId);
    }

    // ---------- Query helpers used in Then steps ----------

    public boolean hasAuditEntry(String operation, String fromAccount, String toAccount) {
        return auditLog.stream().anyMatch(a ->
                a.operation.equals(operation)
                        && a.fromAccount.equals(fromAccount)
                        && a.toAccount.equals(toAccount));
    }

    /** Match an audit entry by operation only (when the step doesn't carry accounts). */
    public boolean hasAuditEntry(String operation) {
        return auditLog.stream().anyMatch(a -> a.operation.equals(operation));
    }

    public int auditEntryCount() {
        return auditLog.size();
    }

    /** Returns the fee amount charged to an account, or null if none found. */
    public BigDecimal feeChargedTo(String accountId) {
        return ledger.stream()
                .filter(l -> l.accountId.equals(accountId) && l.type.equals("FEE"))
                .map(l -> l.amount)
                .findFirst()
                .orElse(null);
    }

    public boolean hasNotification(String user, String type) {
        return notifications.stream().anyMatch(n -> n.user.equals(user) && n.type.equals(type));
    }

    // ---------- Domain types (simple records) ----------

    public static class Account {
        public final String id;
        public final String owner;
        public BigDecimal balance;
        public final String currency;

        public Account(String id, String owner, BigDecimal balance, String currency) {
            this.id = id; this.owner = owner;
            this.balance = balance.setScale(2, RoundingMode.HALF_UP);
            this.currency = currency;
        }
    }

    public record Beneficiary(String name, String accountId, String bank) {}

    public record LoginResponse(int statusCode, boolean success, String message, String token) {}
    public record BalanceResponse(int statusCode, BigDecimal balance, String currency) {}
    public record BeneficiaryResponse(int statusCode, boolean success, Beneficiary beneficiary) {}
    public record TransferResponse(int statusCode, String status, String transactionId) {}

    public record AuditEntry(String txId, String operation, String fromAccount, String toAccount,
                             BigDecimal amount, BigDecimal fee, String description, Instant when) {}

    public record LedgerEntry(String txId, String accountId, String type, BigDecimal amount) {}

    public record Notification(String user, String type, String message, Instant when) {}
}
