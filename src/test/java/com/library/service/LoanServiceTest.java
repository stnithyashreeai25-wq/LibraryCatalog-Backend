
package com.library.service;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.library.entity.BookCopy;
import com.library.entity.CopyStatus;
import com.library.entity.Loan;
import com.library.entity.Member;
import com.library.entity.MemberStatus;
import com.library.repository.BookCopyRepository;
import com.library.repository.LoanRepository;
import com.library.repository.MemberRepository;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private BookCopyRepository bookCopyRepository;

    @InjectMocks
    private LoanService loanService;

    private Member member;
    private BookCopy copy;

    @BeforeEach
    void setUp() {
        member = new Member();
        member.setMemberId(1L);
        member.setMemberStatus(MemberStatus.ACTIVE);

        copy = new BookCopy();
        copy.setCopyId(1L);
        copy.setCopyStatus(CopyStatus.AVAILABLE);
    }

    // Test 1: Successfully issue a book
    @Test
    void issueBookSuccessfully() {
        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        when(bookCopyRepository.findById(1L))
                .thenReturn(Optional.of(copy));

        when(loanRepository.existsByBookCopyCopyIdAndReturnDateIsNull(1L))
                .thenReturn(false);

        when(loanRepository.save(any(Loan.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Loan result = loanService.issueBook(1L, 1L);

        assertNotNull(result);
        assertEquals(CopyStatus.ISSUED, copy.getCopyStatus());
        assertNotNull(result.getIssueDate());
        assertNotNull(result.getDueDate());

        verify(bookCopyRepository).save(copy);
        verify(loanRepository).save(any(Loan.class));
    }

    // Test 2: Inactive member cannot borrow
    @Test
    void inactiveMemberCannotBorrowBook() {
        member.setMemberStatus(MemberStatus.INACTIVE);

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        when(bookCopyRepository.findById(1L))
                .thenReturn(Optional.of(copy));

        assertThrows(IllegalArgumentException.class,
                () -> loanService.issueBook(1L, 1L));

        verify(loanRepository, never()).save(any(Loan.class));
    }

    // Test 3: Unavailable copy cannot be issued
    @Test
    void unavailableCopyCannotBeIssued() {
        copy.setCopyStatus(CopyStatus.ISSUED);

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        when(bookCopyRepository.findById(1L))
                .thenReturn(Optional.of(copy));

        assertThrows(IllegalArgumentException.class,
                () -> loanService.issueBook(1L, 1L));

        verify(loanRepository, never()).save(any(Loan.class));
    }

    // Test 4: Duplicate active loan is rejected
    @Test
    void duplicateActiveLoanIsRejected() {
        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        when(bookCopyRepository.findById(1L))
                .thenReturn(Optional.of(copy));

        when(loanRepository.existsByBookCopyCopyIdAndReturnDateIsNull(1L))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> loanService.issueBook(1L, 1L));

        verify(loanRepository, never()).save(any(Loan.class));
    }

    // Test 5: Successfully return a book
    @Test
    void returnBookSuccessfully() {
        Loan loan = new Loan();
        loan.setLoanId(1L);
        loan.setBookCopy(copy);

        when(loanRepository.findById(1L))
                .thenReturn(Optional.of(loan));

        when(loanRepository.save(loan))
                .thenReturn(loan);

        Loan result = loanService.returnBook(1L, false);

        assertNotNull(result.getReturnDate());
        assertEquals(CopyStatus.AVAILABLE, copy.getCopyStatus());

        verify(bookCopyRepository).save(copy);
        verify(loanRepository).save(loan);
    }

    // Test 6: Damaged book goes into maintenance
    @Test
    void damagedBookReturnSetsCopyToMaintenance() {
        Loan loan = new Loan();
        loan.setLoanId(1L);
        loan.setBookCopy(copy);

        when(loanRepository.findById(1L))
                .thenReturn(Optional.of(loan));

        when(loanRepository.save(loan))
                .thenReturn(loan);

        Loan result = loanService.returnBook(1L, true);

        assertNotNull(result.getReturnDate());
        assertEquals(CopyStatus.MAINTENANCE, copy.getCopyStatus());

        verify(bookCopyRepository).save(copy);
        verify(loanRepository).save(loan);
    }
}
