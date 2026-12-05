package com.finflow.account;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AccountRepository
        extends JpaRepository<Account, Long> {

    List<Account> findAllByCustomer_Id(Long customerId);
}