
package com.library.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.library.entity.Loan;
import com.library.service.LoanService;

@RestController
@RequestMapping("/api/loans")
@CrossOrigin(origins = "http://localhost:4200")
public class LoanController {

    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    @GetMapping
    public List<Loan> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Loan getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/active")
    public List<Loan> getActiveLoans() {
        return service.getActiveLoans();
    }

    @GetMapping("/member/{memberId}")
    public List<Loan> getLoansByMember(@PathVariable Long memberId) {
        return service.getLoansByMember(memberId);
    }

    @GetMapping("/overdue")
    public List<Loan> getOverdueLoans() {
        return service.getOverdueLoans();
    }

    @PostMapping("/issue/{memberId}/{copyId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Loan issueBook(
            @PathVariable Long memberId,
            @PathVariable Long copyId) {
        return service.issueBook(memberId, copyId);
    }

    @PutMapping("/return/{loanId}")
    public Loan returnBook(
            @PathVariable Long loanId,
            @RequestParam(defaultValue = "false") boolean damaged) {
        return service.returnBook(loanId, damaged);
    }
}
