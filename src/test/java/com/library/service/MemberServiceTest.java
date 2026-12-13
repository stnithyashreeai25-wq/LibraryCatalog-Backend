
package com.library.service;

import java.time.LocalDate;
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

import com.library.entity.Member;
import com.library.entity.MemberStatus;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.MemberRepository;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberService memberService;

    private Member member;

    @BeforeEach
    void setUp() {
        member = new Member();
        member.setMemberId(1L);
        member.setMembershipNumber("MEM001");
        member.setFullName("Test Member");
        member.setEmail("test@example.com");
        member.setPhone("9876543210");
        member.setJoinDate(LocalDate.now());
        member.setMemberStatus(MemberStatus.ACTIVE);
    }

    @Test
    void createMemberSuccessfully() {
        when(memberRepository.existsByMembershipNumber("MEM001"))
                .thenReturn(false);
        when(memberRepository.existsByEmail("test@example.com"))
                .thenReturn(false);
        when(memberRepository.save(member)).thenReturn(member);

        Member result = memberService.create(member);

        assertNotNull(result);
        assertEquals("MEM001", result.getMembershipNumber());
        verify(memberRepository).save(member);
    }

    @Test
    void createMemberWithDuplicateMembershipNumber() {
        when(memberRepository.existsByMembershipNumber("MEM001"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> memberService.create(member));

        verify(memberRepository, never()).save(any(Member.class));
    }

    @Test
    void getMemberByIdSuccessfully() {
        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        Member result = memberService.getById(1L);

        assertNotNull(result);
        assertEquals("Test Member", result.getFullName());
    }

    @Test
    void getMemberByIdNotFound() {
        when(memberRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> memberService.getById(99L));
    }
}
