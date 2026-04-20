package com.lostpet.backend.user.account;

import com.lostpet.backend.user.role.Role;

import java.util.stream.Collectors;

public class AccountMapper {


    public static Account toEntity(AccountDTO dto) {
        return Account.builder()
                .username(dto.getUsername())
                .password(dto.getPassword())
                .email(dto.getEmail())
                .id(dto.getId())
                .build();
    }

    public static AccountDTO toDTO(Account entity) {
        return AccountDTO.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .password(null)
                .email(entity.getEmail())
                .roles(entity.getRoles().stream().map(Role::getName).collect(Collectors.toList()))
                .build();
    }
}
