package com.ionut.bdd.context;

import com.ionut.bdd.api.BankingMockApi;
import com.ionut.bdd.api.BankingMockApi.LoginResponse;
import com.ionut.bdd.api.BankingMockApi.BalanceResponse;
import com.ionut.bdd.api.BankingMockApi.BeneficiaryResponse;
import com.ionut.bdd.api.BankingMockApi.TransferResponse;

/**
 * Shared state between step definition classes for a single scenario.
 *
 * Cucumber's PicoContainer DI gives every step class the SAME instance of
 * this context within a scenario, but a FRESH instance per scenario - so we
 * get test isolation for free, without static fields or thread-local hacks.
 *
 * This is the recommended pattern for sharing data (e.g. "the response from
 * the previous When step") across When/Then steps that live in different
 * Java classes.
 */
public class ScenarioContext {

    private final BankingMockApi api = new BankingMockApi();

    // Authenticated user identity for the current scenario
    private String currentUser;
    private String authToken;

    // Last responses captured by When steps and verified by Then steps
    private LoginResponse lastLoginResponse;
    private BalanceResponse lastBalanceResponse;
    private BeneficiaryResponse lastBeneficiaryResponse;
    private TransferResponse lastTransferResponse;

    // Status code of the most recent API call, so the generic
    // "the response status should be {int}" step always checks the right one.
    private Integer lastStatusCode;

    // --- API access ---
    public BankingMockApi api() { return api; }

    // --- Identity ---
    public String getCurrentUser() { return currentUser; }
    public void setCurrentUser(String currentUser) { this.currentUser = currentUser; }

    public String getAuthToken() { return authToken; }
    public void setAuthToken(String authToken) { this.authToken = authToken; }

    // --- Responses ---
    public LoginResponse getLastLoginResponse() { return lastLoginResponse; }
    public void setLastLoginResponse(LoginResponse r) { this.lastLoginResponse = r; }

    public BalanceResponse getLastBalanceResponse() { return lastBalanceResponse; }
    public void setLastBalanceResponse(BalanceResponse r) { this.lastBalanceResponse = r; }

    public BeneficiaryResponse getLastBeneficiaryResponse() { return lastBeneficiaryResponse; }
    public void setLastBeneficiaryResponse(BeneficiaryResponse r) { this.lastBeneficiaryResponse = r; }

    public TransferResponse getLastTransferResponse() { return lastTransferResponse; }
    public void setLastTransferResponse(TransferResponse r) { this.lastTransferResponse = r; }

    // --- Most recent status code ---
    public Integer getLastStatusCode() { return lastStatusCode; }
    public void setLastStatusCode(Integer code) { this.lastStatusCode = code; }
}
