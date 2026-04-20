package com.lostpet.backend.user;

import com.lostpet.backend.user.account.Account;
import com.lostpet.backend.user.account.AccountRepository;
import com.lostpet.backend.user.privilege.Privilege;
import com.lostpet.backend.user.privilege.PrivilegeRepository;
import com.lostpet.backend.user.role.Role;
import com.lostpet.backend.user.role.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

@Component
public class SetupDataLoader implements
        ApplicationListener<ContextRefreshedEvent> {

    boolean alreadySetup = false;
    @Value("${admin_username}")
    private String adminUsername;
    @Value("${admin_email}")
    private String adminEmail;
    @Value("${admin_password}")
    private String adminPassword;

    @Autowired
    private AccountRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PrivilegeRepository privilegeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void onApplicationEvent(ContextRefreshedEvent event) {
        if (alreadySetup)
            return;
        Privilege readPrivilege
                = createPrivilegeIfNotFound("READ_PRIVILEGE");
        Privilege writePrivilege
                = createPrivilegeIfNotFound("WRITE_PRIVILEGE");

        List<Privilege> adminPrivileges = Arrays.asList(
                readPrivilege, writePrivilege);
        createRoleIfNotFound("ROLE_ADMIN", adminPrivileges);
        createRoleIfNotFound("ROLE_STAFF", adminPrivileges);
        createRoleIfNotFound("ROLE_USER", Arrays.asList(readPrivilege));
        Role adminRole = roleRepository.findByName("ROLE_ADMIN");
        createUserIfNotFound(adminEmail, adminUsername, adminPassword, new ArrayList<>(Arrays.asList(adminRole)));
        alreadySetup = true;
    }

    @Transactional
    Privilege createPrivilegeIfNotFound(String name) {

        Privilege privilege = privilegeRepository.findByName(name);
        if (privilege == null) {
            privilege = new Privilege(name);
            privilegeRepository.save(privilege);
        }
        return privilege;
    }

    @Transactional
    Role createRoleIfNotFound(
            String name, Collection<Privilege> privileges) {

        Role role = roleRepository.findByName(name);
        if (role == null) {
            role = new Role(name);
            role.setPrivileges(privileges);
            roleRepository.save(role);
        }
        return role;
    }

    @Transactional
    public Account createUserIfNotFound(final String email, final String username, final String password, final Collection<Role> roles) {
        Account user = userRepository.findByEmail(email);
        if (user == null) {
            user = Account.builder()
                    .email(email)
                    .enabled(true)
                    .roles(roles)
                    .password(passwordEncoder.encode(password))
                    .username(username)
                    .build();

        }
        user.setRoles(roles);
        user = userRepository.save(user);
        return user;
    }

}
