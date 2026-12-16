package com.flatmate.reconciler.controller;

import com.flatmate.reconciler.dto.*;
import com.flatmate.reconciler.entity.Chore;
import com.flatmate.reconciler.entity.DietType;
import com.flatmate.reconciler.entity.Expense;
import com.flatmate.reconciler.entity.Flat;
import com.flatmate.reconciler.entity.Member;
import com.flatmate.reconciler.repository.ChoreRepository;
import com.flatmate.reconciler.repository.ExpenseRepository;
import com.flatmate.reconciler.repository.FlatRepository;
import com.flatmate.reconciler.repository.MemberRepository;
import com.flatmate.reconciler.service.ExpenseService;
import com.flatmate.reconciler.service.SettlementService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/flats")
@CrossOrigin(origins = {"http://localhost:5173", "https://flatmate-reconciler-ui.vercel.app"})
public class FlatController {

    private final FlatRepository flatRepository;
    private final MemberRepository memberRepository;
    private final ExpenseRepository expenseRepository;
    private final ChoreRepository choreRepository;
    private final ExpenseService expenseService;
    private final SettlementService settlementService;

    public FlatController(FlatRepository flatRepository,
                          MemberRepository memberRepository,
                          ExpenseRepository expenseRepository,
                          ChoreRepository choreRepository,
                          ExpenseService expenseService,
                          SettlementService settlementService) {
        this.flatRepository = flatRepository;
        this.memberRepository = memberRepository;
        this.expenseRepository = expenseRepository;
        this.choreRepository = choreRepository;
        this.expenseService = expenseService;
        this.settlementService = settlementService;
    }

    // 1. Get all flats
    @GetMapping
    public List<FlatDTO> getAllFlats() {
        return flatRepository.findAll().stream()
                .map(FlatDTO::new)
                .collect(Collectors.toList());
    }

    // 2. Create a new flat with auto-generated 6-char invite code
    @PostMapping
    public ResponseEntity<?> createFlat(@RequestBody CreateFlatRequest request) {
        if (request.getName() == null || request.getName().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Flat name is required"));
        }
        Flat flat = new Flat();
        flat.setName(request.getName().trim());
        flat.setInviteCode(UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        Flat saved = flatRepository.save(flat);
        return ResponseEntity.status(HttpStatus.CREATED).body(new FlatDTO(saved));
    }

    // 3. Join/Find flat by invite code
    @GetMapping("/invite/{code}")
    public ResponseEntity<?> getFlatByInviteCode(@PathVariable String code) {
        return flatRepository.findByInviteCode(code.trim().toUpperCase())
                .<ResponseEntity<?>>map(flat -> ResponseEntity.ok(new FlatDTO(flat)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Invalid invite code")));
    }

    // 4. Get all roommates in a flat
    @GetMapping("/{flatId}/members")
    public List<MemberDTO> getMembers(@PathVariable Long flatId) {
        return memberRepository.findByFlatId(flatId).stream()
                .map(MemberDTO::new)
                .collect(Collectors.toList());
    }

    // 5. Add a new roommate to a flat
    @PostMapping("/{flatId}/members")
    public ResponseEntity<?> addMember(@PathVariable Long flatId, @RequestBody AddMemberRequest request) {
        if (request.getName() == null || request.getName().isBlank() ||
                request.getUpiId() == null || request.getUpiId().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Name and UPI ID are required"));
        }

        Flat flat = flatRepository.findById(flatId).orElse(null);
        if (flat == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Flat not found"));
        }

        Member member = new Member();
        member.setFlat(flat);
        member.setName(request.getName().trim());
        member.setUpiId(request.getUpiId().trim());
        member.setDietType(request.getDietType() != null ? request.getDietType() : DietType.VEG);

        Member saved = memberRepository.save(member);
        return ResponseEntity.status(HttpStatus.CREATED).body(new MemberDTO(saved));
    }

    // 6. Get all expenses in a flat
    @GetMapping("/{flatId}/expenses")
    @Transactional(readOnly = true)
    public List<ExpenseResponseDTO> getExpenses(@PathVariable Long flatId) {
        return expenseRepository.findByFlatIdOrderByExpenseDateDesc(flatId).stream()
                .map(ExpenseResponseDTO::new)
                .collect(Collectors.toList());
    }

    // 7. Log a new bill
    @PostMapping("/{flatId}/expenses")
    public ResponseEntity<?> addExpense(@PathVariable Long flatId, @RequestBody CreateExpenseRequest request) {
        try {
            request.setFlatId(flatId);
            Expense saved = expenseService.createExpense(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(new ExpenseResponseDTO(saved));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", ex.getMessage()));
        }
    }

    // 8. Calculate minimum UPI settlements
    @GetMapping("/{flatId}/settlements")
    public List<SettlementDTO> getSettlements(@PathVariable Long flatId) {
        return settlementService.calculateMinimalSettlements(flatId);
    }

    // 9. Get all chores & whose turn it is
    @GetMapping("/{flatId}/chores")
    @Transactional(readOnly = true)
    public List<ChoreDTO> getChores(@PathVariable Long flatId) {
        return choreRepository.findByFlatId(flatId).stream()
                .map(ChoreDTO::new)
                .collect(Collectors.toList());
    }

    // 10. Create a new rotating chore (e.g., "20L Water Can", "Trash Disposal")
    @PostMapping("/{flatId}/chores")
    public ResponseEntity<?> createChore(@PathVariable Long flatId, @RequestBody Map<String, String> body) {
        String title = body.get("title");
        if (title == null || title.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Chore title is required"));
        }

        Flat flat = flatRepository.findById(flatId).orElse(null);
        List<Member> members = memberRepository.findByFlatId(flatId);
        if (flat == null || members.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Flat must have at least one roommate first"));
        }

        Chore chore = new Chore();
        chore.setFlat(flat);
        chore.setTitle(title.trim());
        chore.setCurrentMember(members.get(0));
        Chore saved = choreRepository.save(chore);

        return ResponseEntity.status(HttpStatus.CREATED).body(new ChoreDTO(saved));
    }

    // 11. Mark chore done & rotate turn to the next roommate using modulo arithmetic
    @PostMapping("/{flatId}/chores/{choreId}/complete")
    @Transactional
    public ResponseEntity<?> completeAndRotateChore(@PathVariable Long flatId, @PathVariable Long choreId) {
        Chore chore = choreRepository.findById(choreId).orElse(null);
        List<Member> members = memberRepository.findByFlatId(flatId);

        if (chore == null || !chore.getFlat().getId().equals(flatId) || members.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Chore or members not found"));
        }

        int currentIdx = -1;
        for (int i = 0; i < members.size(); i++) {
            if (members.get(i).getId().equals(chore.getCurrentMember().getId())) {
                currentIdx = i;
                break;
            }
        }

        int nextIdx = (currentIdx + 1) % members.size();
        chore.setCurrentMember(members.get(nextIdx));
        chore.setLastCompletedAt(LocalDateTime.now());
        Chore updated = choreRepository.save(chore);

        return ResponseEntity.ok(new ChoreDTO(updated));
    }
}