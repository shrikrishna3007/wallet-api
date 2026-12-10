package com.wallet.api.service;

import com.wallet.api.dto.TransferRequest;
import com.wallet.api.model.AccountEntity;
import com.wallet.api.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
public class AccountServiceTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @BeforeEach
    void clearAccounts() {
        accountRepository.deleteAll();
    }

    @Test
    void transfersMoneyBetweenAccounts() {
        AccountEntity source = createAccountWithBalance(1_000L);
        AccountEntity destination = createAccountWithBalance(200L);

        accountService.transferAmount(transfer(source, destination, 350L));

        assertEquals(650L, accountRepository.findById(source.getAccountId()).orElseThrow().getBalance());
        assertEquals(550L, accountRepository.findById(destination.getAccountId()).orElseThrow().getBalance());
    }

    @Test
    void rejectsTransferWhenSourceHasInsufficientFunds() {
        AccountEntity source = createAccountWithBalance(100L);
        AccountEntity destination = createAccountWithBalance(200L);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.transferAmount(transfer(source, destination, 150L))
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals(100L, accountRepository.findById(source.getAccountId()).orElseThrow().getBalance());
        assertEquals(200L, accountRepository.findById(destination.getAccountId()).orElseThrow().getBalance());
    }

    private AccountEntity createAccountWithBalance(long balance) {
        AccountEntity account = new AccountEntity();
        account.setBalance(balance);
        return accountRepository.save(account);
    }

    private TransferRequest transfer(AccountEntity source, AccountEntity destination, long amount) {
        TransferRequest request = new TransferRequest();
        request.setFromAccountId(source.getAccountId());
        request.setToAccountId(destination.getAccountId());
        request.setAmountInPaise(amount);
        return request;
    }
}
