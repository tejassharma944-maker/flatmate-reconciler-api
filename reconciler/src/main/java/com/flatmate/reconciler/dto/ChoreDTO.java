package com.flatmate.reconciler.dto;

import com.flatmate.reconciler.entity.Chore;
import java.time.LocalDateTime;

public class ChoreDTO {
    private Long id;
    private String title;
    private Long currentMemberId;
    private String currentMemberName;
    private LocalDateTime lastCompletedAt;

    public ChoreDTO(Chore chore) {
        this.id = chore.getId();
        this.title = chore.getTitle();
        this.currentMemberId = chore.getCurrentMember().getId();
        this.currentMemberName = chore.getCurrentMember().getName();
        this.lastCompletedAt = chore.getLastCompletedAt();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public Long getCurrentMemberId() { return currentMemberId; }
    public String getCurrentMemberName() { return currentMemberName; }
    public LocalDateTime getLastCompletedAt() { return lastCompletedAt; }
}