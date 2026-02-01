package com.familysubscriptionmanager.fsm.service;

import com.familysubscriptionmanager.fsm.dto.auth.AuthResponse;
import com.familysubscriptionmanager.fsm.dto.auth.LoginRequest;
import com.familysubscriptionmanager.fsm.dto.auth.SignupRequest;
import com.familysubscriptionmanager.fsm.exception.BadRequestException;
import com.familysubscriptionmanager.fsm.model.GroupInvite;
import com.familysubscriptionmanager.fsm.model.GroupMember;
import com.familysubscriptionmanager.fsm.model.User;
import com.familysubscriptionmanager.fsm.repository.GroupInviteRepository;
import com.familysubscriptionmanager.fsm.repository.GroupMemberRepository;
import com.familysubscriptionmanager.fsm.repository.UserRepository;
import com.familysubscriptionmanager.fsm.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final GroupInviteRepository groupInviteRepository;
    private final GroupMemberRepository groupMemberRepository;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtTokenProvider tokenProvider, GroupInviteRepository groupInviteRepository,
                       GroupMemberRepository groupMemberRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.groupInviteRepository = groupInviteRepository;
        this.groupMemberRepository = groupMemberRepository;
    }

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }
        User user = new User();
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPhone(request.getPhone());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user = userRepository.save(user);
        List<GroupInvite> invites = groupInviteRepository.findByEmail(user.getEmail());
        for (GroupInvite inv : invites) {
            GroupMember member = new GroupMember(user.getId(), inv.getGroupId(), inv.getRole());
            member.setAccessSetIds(inv.getAccessSetIds());
            groupMemberRepository.save(member);
            groupInviteRepository.delete(inv);
        }
        String token = tokenProvider.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(token, user.getId(), user.getEmail());
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new org.springframework.security.authentication.BadCredentialsException("Invalid credentials"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new org.springframework.security.authentication.BadCredentialsException("Invalid credentials");
        }
        String token = tokenProvider.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(token, user.getId(), user.getEmail());
    }
}
