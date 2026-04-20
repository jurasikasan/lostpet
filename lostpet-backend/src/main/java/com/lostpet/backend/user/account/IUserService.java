package com.lostpet.backend.user.account;

import com.lostpet.backend.user.token.VerificationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.transaction.annotation.Transactional;

public interface IUserService {

    Account registerNewUserAccount(Account userDto)
            throws UserAlreadyExistException;

    Account getUser(String verificationToken);

    void saveRegisteredUser(Account user);

    void createVerificationToken(Account user, String token);

    VerificationToken getVerificationToken(String VerificationToken);

    @Transactional
    Account loadUserByEmail(String username)
            throws UsernameNotFoundException;
}