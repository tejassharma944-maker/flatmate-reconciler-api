package com.flatmate.reconciler.dto;

import com.flatmate.reconciler.entity.Flat;

public class FlatDTO {
    private Long id;
    private String name;
    private String inviteCode;

    public FlatDTO(Flat flat) {
        this.id = flat.getId();
        this.name = flat.getName();
        this.inviteCode = flat.getInviteCode();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getInviteCode() { return inviteCode; }
}