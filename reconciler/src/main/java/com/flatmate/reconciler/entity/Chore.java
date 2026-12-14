package com.flatmate.reconciler.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "chores")
public class Chore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "flat_id", nullable = false)
    private Flat flat;

    @Column(nullable = false, length = 100)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_member_id", nullable = false)
    private Member currentMember;

    @Column(name = "last_completed_at")
    private LocalDateTime lastCompletedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Flat getFlat() { return flat; }
    public void setFlat(Flat flat) { this.flat = flat; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Member getCurrentMember() { return currentMember; }
    public void setCurrentMember(Member currentMember) { this.currentMember = currentMember; }

    public LocalDateTime getLastCompletedAt() { return lastCompletedAt; }
    public void setLastCompletedAt(LocalDateTime lastCompletedAt) { this.lastCompletedAt = lastCompletedAt; }
}