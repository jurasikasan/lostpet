package com.lostpet.backend.user.account;

import com.lostpet.backend.user.OnRegistrationCompleteEvent;
import com.lostpet.backend.user.token.VerificationToken;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.security.Principal;
import java.util.Calendar;

@RequiredArgsConstructor
@RestController
@CrossOrigin
@RequestMapping("/users")
class AccountController {
    @Autowired
    ApplicationEventPublisher eventPublisher;
    @Autowired
    private UserServiceImpl service;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @PostMapping
    private ResponseEntity<Void> createUser(@RequestBody AccountDTO newAccountRequestDTO, UriComponentsBuilder ucb, Principal principal) throws UserAlreadyExistException {

        Account newAccountRequest = AccountMapper.toEntity(newAccountRequestDTO);
        Account created = service.registerNewUserAccount(newAccountRequest);

        String appUrl = ucb.toUriString();
        eventPublisher.publishEvent(new OnRegistrationCompleteEvent(created, appUrl));

        URI locationOfNewRequest = ucb
                .path("users/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(locationOfNewRequest).build();
    }


    @GetMapping("/registration-confirm")
    public RedirectView confirmRegistration(@RequestParam("token") String token) {

        VerificationToken verificationToken = service.getVerificationToken(token);
        if (verificationToken == null) {
            return new RedirectView(frontendUrl);
        }

        Account user = verificationToken.getUser();
        Calendar cal = Calendar.getInstance();
        if ((verificationToken.getExpiryDate().getTime() - cal.getTime().getTime()) <= 0) {
            return new RedirectView(frontendUrl);
        }

        user.setEnabled(true);
        service.saveRegisteredUser(user);
        return new RedirectView(frontendUrl);
    }

    @GetMapping("/me")
    private ResponseEntity<AccountDTO> getUser(Principal principal) {
        Account account = service.loadUserByEmail(principal.getName());
        AccountDTO dto = AccountMapper.toDTO(account);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/me")
    private ResponseEntity<Void> updateUser(@RequestBody AccountDTO accountDTO, Principal principal) {
        Account account = service.loadUserByEmail(principal.getName());
        Account updated = AccountMapper.toEntity(accountDTO);
        updated.setId(account.getId());
        service.saveRegisteredUser(updated);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    private ResponseEntity<Page<AccountDTO>> findAll(
            @PageableDefault(value = 20, page = 0) Pageable pageable,
            Principal principal) {
        var pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), pageable.getSortOr(Sort.by(Sort.Direction.DESC, "id")));
        Page<Account> page = service.loadPage(pageRequest);
        Page<AccountDTO> dtoPage = page.map(AccountMapper::toDTO);
        return ResponseEntity.ok(dtoPage);
    }

    @PutMapping("/{id}")
    private ResponseEntity<Void> updateUserById(@PathVariable Long id, @RequestBody AccountDTO accountDTO, Principal principal) {
        if (!service.existsUserById(id)) {
            return ResponseEntity.notFound().build();
        }
        Account updated = AccountMapper.toEntity(accountDTO);
        updated.setId(id);
        service.saveRegisteredUser(updated);
        return ResponseEntity.noContent().build();
    }

}
