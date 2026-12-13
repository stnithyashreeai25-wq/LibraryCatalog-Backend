
package com.library.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.library.entity.Member;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.MemberRepository;

@Service
@Transactional
public class MemberService {

    private final MemberRepository repository;

    public MemberService(MemberRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Member> getAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Member getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Member not found with id: " + id));
    }

    public Member create(Member member) {
        member.setMemberId(null);

        if (repository.existsByMembershipNumber(member.getMembershipNumber())) {
            throw new IllegalArgumentException(
                    "A member with this membership number already exists.");
        }

        if (repository.existsByEmail(member.getEmail())) {
            throw new IllegalArgumentException(
                    "A member with this email already exists.");
        }

        return repository.save(member);
    }

    public Member update(Long id, Member updated) {
        Member existing = getById(id);

        repository.findByMembershipNumber(updated.getMembershipNumber())
                .ifPresent(found -> {
                    if (!found.getMemberId().equals(id)) {
                        throw new IllegalArgumentException(
                                "Another member already uses this membership number.");
                    }
                });

        repository.findByEmail(updated.getEmail())
                .ifPresent(found -> {
                    if (!found.getMemberId().equals(id)) {
                        throw new IllegalArgumentException(
                                "Another member already uses this email.");
                    }
                });

        existing.setMembershipNumber(updated.getMembershipNumber());
        existing.setFullName(updated.getFullName());
        existing.setEmail(updated.getEmail());
        existing.setPhone(updated.getPhone());
        existing.setJoinDate(updated.getJoinDate());
        existing.setMemberStatus(updated.getMemberStatus());

        return repository.save(existing);
    }

    public void delete(Long id) {
        Member existing = getById(id);
        repository.delete(existing);
    }
}
