package com.finflow.account;

import com.finflow.account.dto.AccountRequest;
import com.finflow.account.dto.AccountResponse;
import com.finflow.account.dto.AccountStatusRequest;

import com.finflow.customer.Customer;
import com.finflow.customer.CustomerRepository;

import com.finflow.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository) {

        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public AccountResponse createAccount(AccountRequest request) {

        Customer customer = customerRepository
                .findById(request.customerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));

        Account account = new Account(
                customer,
                generateAccountNumber()
        );

        Account savedAccount = accountRepository.save(account);

        return toResponse(savedAccount);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts() {

        return accountRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAccountsByCustomer(Long customerId) {

        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found");
        }

        return accountRepository.findAllByCustomer_Id(customerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccountById(Long id) {

        return toResponse(findAccount(id));
    }

    @Transactional
public AccountResponse updateAccountStatus(
        Long id, AccountStatusRequest request) {

    Account account = accountRepository
            .findByIdForUpdate(id)
            .orElseThrow(() ->
                    new ResourceNotFoundException("Account not found"));

    account.changeStatus(request.status());

    accountRepository.flush();

    return toResponse(account);
}
    private Account findAccount(Long id) {

        return accountRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Account not found"));
    }

    private String generateAccountNumber() {

        return "FF-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 24);
    }

    private AccountResponse toResponse(Account account) {

        return new AccountResponse(
                account.getId(),
                account.getCustomer().getId(),
                account.getAccountNumber(),
                account.getBalance(),
                account.getStatus(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }
}