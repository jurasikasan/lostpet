package com.lostpet.backend.user.account;

import com.lostpet.backend.user.privilege.Privilege;
import com.lostpet.backend.user.role.Role;
import com.lostpet.backend.user.role.RoleRepository;
import com.lostpet.backend.user.token.VerificationToken;
import com.lostpet.backend.user.token.VerificationTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

@Service
@Transactional
public class UserServiceImpl implements IUserService, UserDetailsService {
    @Autowired
    private AccountRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private VerificationTokenRepository tokenRepository;

    @Override
    public Account registerNewUserAccount(Account account)
            throws UserAlreadyExistException {
        if (emailExist(account.getEmail())) {
            throw new UserAlreadyExistException("There is an account with that email address: " + account.getEmail());
        }
        Role role = roleRepository.findByName("ROLE_USER");
        account.setRoles(Arrays.asList(role));
        account.setPassword(passwordEncoder.encode(account.getPassword()));
        account.setEnabled(true); // TODO this one off if confirm links used
        return userRepository.save(account);
    }

    private boolean emailExist(String email) {
        return userRepository.findByEmail(email) != null;
    }

    @Override
    public Account getUser(String verificationToken) {
        return tokenRepository.findByToken(verificationToken).getUser();
    }

    @Override
    public VerificationToken getVerificationToken(String VerificationToken) {
        return tokenRepository.findByToken(VerificationToken);
    }

    @Override
    public void saveRegisteredUser(Account user) {
        userRepository.save(user);
    }

    @Override
    public void createVerificationToken(Account user, String token) {
        VerificationToken myToken = VerificationToken.builder()
                .user(user)
                .token(token)
                .expiryDate(VerificationToken.calculateExpiryDate(VerificationToken.EXPIRATION))
                .build();
        tokenRepository.save(myToken);
    }

    @Transactional
    @Override
    public Account loadUserByEmail(final String email)
            throws UsernameNotFoundException {
        final Account account = this.userRepository.findByEmail(email);
        if (account == null) {
            throw new UsernameNotFoundException("Unknown user " + email);
        }
        return account;
    }

    @Transactional
    public boolean existsUserById(final Long id) {
        return this.userRepository.existsById(id);
    }

    @Transactional
    public Page<Account> loadPage(final PageRequest request){
        return this.userRepository.findAll(request);
    }

    @Override
    @Transactional
    public UserDetails loadUserByUsername(final String username)
            throws UsernameNotFoundException {
        final Account account = this.userRepository.findByEmail(username);
        if (account == null) {
            throw new UsernameNotFoundException("Unknown user " + username);
        }
        return User.withUsername(account.getEmail())
                .password(account.getPassword())
                .disabled(!account.isEnabled())
                .authorities(getAuthorities(account.getRoles()))
                .build();
    }


    private Collection<? extends GrantedAuthority> getAuthorities(
            Collection<Role> roles) {

        return getGrantedAuthorities(getPrivileges(roles));
    }

    private List<String> getPrivileges(Collection<Role> roles) {
        List<String> privileges = new ArrayList<>();
        List<Privilege> collection = new ArrayList<>();
        for (Role role : roles) {
            privileges.add(role.getName());
            collection.addAll(role.getPrivileges());
        }
        for (Privilege item : collection) {
            privileges.add(item.getName());
        }
        return privileges;
    }

    private List<GrantedAuthority> getGrantedAuthorities(List<String> privileges) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        for (String privilege : privileges) {
            authorities.add(new SimpleGrantedAuthority(privilege));
        }
        return authorities;
    }
}
