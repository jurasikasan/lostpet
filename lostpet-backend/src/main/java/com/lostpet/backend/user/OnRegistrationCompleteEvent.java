package com.lostpet.backend.user;

import com.lostpet.backend.user.account.Account;
import lombok.*;
import org.springframework.context.ApplicationEvent;


@EqualsAndHashCode(callSuper = true)
@Data
@Builder
public class OnRegistrationCompleteEvent extends ApplicationEvent {
    private Account user;
    private String appUrl;

    public OnRegistrationCompleteEvent(
            Account user, String appUrl) {
        super(user);

        this.user = user;
        this.appUrl = appUrl;
    }
}