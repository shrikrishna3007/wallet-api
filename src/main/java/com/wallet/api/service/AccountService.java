package com.wallet.api.service;

import com.wallet.api.dto.DepositRequest;
import com.wallet.api.dto.TransferRequest;
import com.wallet.api.dto.response.AccountResponse;
import com.wallet.api.model.AccountEntity;
import com.wallet.api.repository.AccountRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public AccountResponse createAccount() {
        AccountEntity account = new AccountEntity();
        account.setBalance(0L);

        AccountEntity savedAccount = accountRepository.save(account);
        return new AccountResponse(savedAccount.getAccountId(),savedAccount.getBalance());
    }

    @Transactional
    public AccountResponse depositAmount(Long accountId, DepositRequest depositRequest) {
        if (depositRequest.getAmountInPaise() == null || depositRequest.getAmountInPaise() <= 0){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Deposit amount should be positive!"
            );
        }
        AccountEntity account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Account not found"
                ));

        account.setBalance(Math.addExact(
                account.getBalance(), depositRequest.getAmountInPaise()
        ));

        AccountEntity saved = accountRepository.save(account);
        return new AccountResponse(saved.getAccountId(), saved.getBalance());
    }

    @Transactional
    public void transferAmount(TransferRequest transferRequest) {
        Long amount = transferRequest.getAmountInPaise();

        if (amount == null || amount <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Transfer amount must be positive!"
            );
        }

        if (transferRequest.getFromAccountId().equals(transferRequest.getToAccountId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Source and destination must differ"
            );
        }

        AccountEntity from = accountRepository.findById(transferRequest.getFromAccountId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Source account not found"
                ));

        AccountEntity to = accountRepository.findById(transferRequest.getToAccountId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Destination account not found"
                ));

        if (from.getBalance() < amount) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Insufficient funds"
            );
        }

        from.setBalance(from.getBalance() - amount);
        to.setBalance(Math.addExact(to.getBalance(), amount));

        accountRepository.save(from);
        accountRepository.save(to);

    }

    public AccountResponse getBalance(Long accountId) {
        AccountEntity account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account Not Found!"));
        return new AccountResponse(account.getAccountId(), account.getBalance());
    }
}
