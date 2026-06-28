package com.ecommerce.service;

import com.ecommerce.domain.Member;
import com.ecommerce.dto.Dtos.*;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MemberService {

    private final MemberRepository memberRepo;

    public MemberService(MemberRepository memberRepo) {
        this.memberRepo = memberRepo;
    }

    @Transactional(readOnly = true)
    public MemberResponse getMember(String memberId) {
        return Mapper.member(findOrThrow(memberId));
    }

    public MemberResponse updateMember(String memberId, MemberUpdateRequest req) {
        Member m = findOrThrow(memberId);
        if (req.firstName() != null) m.setFirstName(req.firstName());
        if (req.lastName() != null)  m.setLastName(req.lastName());
        if (req.phone() != null)     m.setPhone(req.phone());
        if (req.address() != null)   m.setAddress(Mapper.addressEntity(req.address()));
        return Mapper.member(memberRepo.save(m));
    }

    @Transactional(readOnly = true)
    public RoleEntitlementResponse getRoles(String memberId) {
        Member m = findOrThrow(memberId);
        return new RoleEntitlementResponse(m.getRoles(), m.getEntitlements());
    }

    private Member findOrThrow(String id) {
        return memberRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + id));
    }
}
