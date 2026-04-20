package com.lostpet.backend.user.token;

import com.lostpet.backend.user.account.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VerificationTokenRepository
        extends JpaRepository<VerificationToken, Long> {

    VerificationToken findByToken(String token);

    VerificationToken findByUser(Account user);
}