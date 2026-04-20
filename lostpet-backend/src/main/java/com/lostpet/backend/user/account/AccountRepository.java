package com.lostpet.backend.user.account;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface AccountRepository
        extends JpaRepository<Account, Long>,
        PagingAndSortingRepository<Account, Long> {
    Account findByUsername(final String username);
    Account findByEmail(final String email);
}
