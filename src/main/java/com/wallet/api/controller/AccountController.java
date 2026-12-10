package com.wallet.api.controller;

import com.wallet.api.dto.DepositRequest;
import com.wallet.api.dto.TransferRequest;
import com.wallet.api.dto.response.AccountResponse;
import com.wallet.api.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/account")
    public ResponseEntity<AccountResponse> createAccount(){
        AccountResponse response = accountService.createAccount();

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/deposit/{accountId}")
    public ResponseEntity<AccountResponse> depositAmount(@PathVariable Long accountId, @RequestBody DepositRequest depositRequest){
        AccountResponse response = accountService.depositAmount(accountId, depositRequest);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @PostMapping("/transfer")
    public ResponseEntity<Void> transferAmount(@RequestBody TransferRequest transferRequest){
        accountService.transferAmount(transferRequest);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @GetMapping("/account/{accountId}/balance")
    public ResponseEntity<AccountResponse> getBalance(@PathVariable Long accountId){
        AccountResponse response = accountService.getBalance(accountId);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
