package com.ecommerce.service;

import com.ecommerce.domain.*;
import com.ecommerce.dto.Dtos.*;
import com.ecommerce.exception.ConflictException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.MemberRepository;
import com.ecommerce.repository.WalletRepository;
import com.ecommerce.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class AuthService {

    private final MemberRepository memberRepo;
    private final WalletRepository walletRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtProvider;

    public AuthService(MemberRepository memberRepo, WalletRepository walletRepo,
                       PasswordEncoder passwordEncoder, JwtTokenProvider jwtProvider) {
        this.memberRepo = memberRepo;
        this.walletRepo = walletRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
    }

    public AuthTokenResponse login(LoginRequest req) {
        Member member = memberRepo.findByEmail(req.email())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + req.email()));
        if (!passwordEncoder.matches(req.password(), member.getPasswordHash())) {
            throw new ResourceNotFoundException("Invalid credentials");
        }
        String role = member.getRoles().isEmpty() ? "CUSTOMER" : member.getRoles().get(0).toUpperCase();
        String token = jwtProvider.generateToken(member.getId(), role);
        return new AuthTokenResponse(token, "Bearer", 86400, null);
    }

    public AuthTokenResponse guestSession() {
        String guestId = "guest-" + System.currentTimeMillis();
        String token = jwtProvider.generateGuestToken(guestId);
        return new AuthTokenResponse(token, "Bearer", 3600, null);
    }

    public MemberResponse register(MemberCreateRequest req) {
        if (memberRepo.existsByEmail(req.email())) {
            throw new ConflictException("Email already registered: " + req.email());
        }
        Member member = Member.builder()
                .email(req.email())
                .passwordHash(passwordEncoder.encode(req.password()))
                .firstName(req.firstName())
                .lastName(req.lastName())
                .phone(req.phone())
                .type(MemberType.REGISTERED)
                .roles(List.of("customer"))
                .build();
        member = memberRepo.save(member);

        // Create default wallet
        walletRepo.save(Wallet.builder()
                .memberId(member.getId())
                .balance(BigDecimal.ZERO)
                .currency("USD")
                .giftPoints(0)
                .build());

        return Mapper.member(member);
    }
}
