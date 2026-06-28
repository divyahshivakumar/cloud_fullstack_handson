package com.ecommerce.controller;

import com.ecommerce.dto.Dtos.*;
import com.ecommerce.service.AuthService;
import com.ecommerce.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/members")
@Tag(name = "Members", description = "Guest and registered user management, roles & entitlements")
public class MemberController {

    private final AuthService authService;
    private final MemberService memberService;

    public MemberController(AuthService authService, MemberService memberService) {
        this.authService = authService;
        this.memberService = memberService;
    }

    @PostMapping
    @Operation(summary = "Register a new member")
    public ResponseEntity<MemberResponse> register(@RequestBody MemberCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(req));
    }

    @GetMapping("/{memberId}")
    @Operation(summary = "Get member profile", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<MemberResponse> getMember(@PathVariable String memberId) {
        return ResponseEntity.ok(memberService.getMember(memberId));
    }

    @PatchMapping("/{memberId}")
    @Operation(summary = "Update member profile", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<MemberResponse> updateMember(@PathVariable String memberId,
                                                        @RequestBody MemberUpdateRequest req) {
        return ResponseEntity.ok(memberService.updateMember(memberId, req));
    }

    @GetMapping("/{memberId}/roles")
    @Operation(summary = "Get roles and entitlements", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<RoleEntitlementResponse> getRoles(@PathVariable String memberId) {
        return ResponseEntity.ok(memberService.getRoles(memberId));
    }
}
