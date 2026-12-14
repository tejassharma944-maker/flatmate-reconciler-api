package com.flatmate.reconciler.dto;

import com.flatmate.reconciler.entity.DietType;
import com.flatmate.reconciler.entity.Member;

public class MemberDTO {
    private Long id;
    private String name;
    private String upiId;
    private DietType dietType;

    public MemberDTO(Member m) {
        this.id = m.getId();
        this.name = m.getName();
        this.upiId = m.getUpiId();
        this.dietType = m.getDietType();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getUpiId() { return upiId; }
    public DietType getDietType() { return dietType; }
}