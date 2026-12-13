
package com.library.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.library.entity.Loan;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findByReturnDateIsNull();

    List<Loan> findByMemberMemberId(Long memberId);

    List<Loan> findByBookCopyCopyId(Long copyId);

    boolean existsByBookCopyCopyIdAndReturnDateIsNull(Long copyId);

    List<Loan> findByReturnDateIsNullAndDueDateBefore(
            java.time.LocalDate date
    );
}
