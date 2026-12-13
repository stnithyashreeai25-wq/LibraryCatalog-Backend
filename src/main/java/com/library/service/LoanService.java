
package com.library.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.library.entity.BookCopy;
import com.library.entity.CopyStatus;
import com.library.entity.Loan;
import com.library.entity.Member;
import com.library.entity.MemberStatus;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.BookCopyRepository;
import com.library.repository.LoanRepository;
import com.library.repository.MemberRepository;

@Service
@Transactional
public class LoanService {

    private final LoanRepository loanRepository;
    private final MemberRepository memberRepository;
    private final BookCopyRepository bookCopyRepository;

    public LoanService(
            LoanRepository loanRepository,
            MemberRepository memberRepository,
            BookCopyRepository bookCopyRepository) {
        this.loanRepository = loanRepository;
        this.memberRepository = memberRepository;
        this.bookCopyRepository = bookCopyRepository;
    }

    @Transactional(readOnly = true)
    public List<Loan> getAll() {
        return loanRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Loan getById(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Loan not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Loan> getActiveLoans() {
        return loanRepository.findByReturnDateIsNull();
    }

    @Transactional(readOnly = true)
    public List<Loan> getLoansByMember(Long memberId) {
        return loanRepository.findByMemberMemberId(memberId);
    }

    @Transactional(readOnly = true)
    public List<Loan> getOverdueLoans() {
        return loanRepository.findByReturnDateIsNullAndDueDateBefore(
                LocalDate.now());
    }

    public Loan issueBook(Long memberId, Long copyId) {

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Member not found with id: " + memberId));

        BookCopy copy = bookCopyRepository.findById(copyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Book copy not found with id: " + copyId));

        if (member.getMemberStatus() != MemberStatus.ACTIVE) {
            throw new IllegalArgumentException("Only active members can borrow books.");
        }

        if (copy.getCopyStatus() != CopyStatus.AVAILABLE) {
            throw new IllegalArgumentException("Book copy is not available.");
        }

        if (loanRepository.existsByBookCopyCopyIdAndReturnDateIsNull(copyId)) {
            throw new IllegalArgumentException("This book copy already has an active loan.");
        }

        Loan loan = new Loan();
        loan.setMember(member);
        loan.setBookCopy(copy);
        loan.setIssueDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(14));

        copy.setCopyStatus(CopyStatus.ISSUED);
        bookCopyRepository.save(copy);

        return loanRepository.save(loan);
    }

    public Loan returnBook(Long loanId, boolean damaged) {

        Loan loan = getById(loanId);

        if (loan.getReturnDate() != null) {
            throw new IllegalArgumentException("This book has already been returned.");
        }

        loan.setReturnDate(LocalDate.now());

        BookCopy copy = loan.getBookCopy();

        if (damaged) {
            copy.setCopyStatus(CopyStatus.MAINTENANCE);
        } else {
            copy.setCopyStatus(CopyStatus.AVAILABLE);
        }

        bookCopyRepository.save(copy);

        return loanRepository.save(loan);
    }
}
