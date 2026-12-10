package com.wallet.api.dto.response;

import lombok.Data;

@Data
public class AccountResponse {

    private Long id;
    private long balance;

    public AccountResponse(Long accountId, long balance) {
        this.id = accountId;
        this.balance = balance;
    }
}
