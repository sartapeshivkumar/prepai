package com.prepai.service;

import com.prepai.dto.auth.*;
import com.prepai.entity.JobRole;
import com.prepai.entity.Role;
import com.prepai.entity.User;
import com.prepai.entity.UserProfile;
import com.prepai.exception.BadRequestException;
import com.prepai.repository.JobRoleRepository;
import com.prepai.repository.UserProfileRepository;
import com.prepai.repository.UserRepository;
import com.prepai.security.JwtService;
import com.prepai.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final JobRoleRepository jobRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final AiProviderService aiProviderService;

    public AuthService(UserRepository userRepository,
                       UserProfileRepository profileRepository,
                       JobRoleRepository jobRoleRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager,
                       AiProviderService aiProviderService) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.jobRoleRepository = jobRoleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.aiProviderService = aiProviderService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmailIgnoreCase(req.email().trim())) {
            throw new BadRequestException("An account with this email already exists.");
        }

        User user = new User(
                req.fullName().trim(),
                req.email().trim().toLowerCase(),
                passwordEncoder.encode(req.password()),
                Role.STUDENT
        );
        user = userRepository.save(user);

        UserProfile profile = new UserProfile(user);
        if (req.experienceLevel() != null && !req.experienceLevel().isBlank()) {
            profile.setExperienceLevel(req.experienceLevel().trim());
        }
        String roleName = (req.targetRole() != null && !req.targetRole().isBlank())
                ? req.targetRole().trim() : "Java Developer";
        JobRole jobRole = jobRoleRepository.findByNameIgnoreCase(roleName).orElse(null);
        profile.setTargetJobRole(jobRole);
        profile.setSkills(jobRole != null ? jobRole.getCoreSkills() : "Java, Spring Boot, SQL, Git");
        profileRepository.save(profile);

        UserPrincipal principal = new UserPrincipal(user);
        String token = jwtService.generateToken(principal);
        return new AuthResponse(token, "Bearer", toSummary(user), aiProviderService.getActiveMode());
    }

    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email().trim().toLowerCase(), req.password())
        );
        User user = userRepository.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> new BadRequestException("Invalid email or password."));
        UserPrincipal principal = new UserPrincipal(user);
        String token = jwtService.generateToken(principal);
        return new AuthResponse(token, "Bearer", toSummary(user), aiProviderService.getActiveMode());
    }

    @Transactional
    public Map<String, String> requestPasswordReset(ForgotPasswordRequest req) {
        User user = userRepository.findByEmailIgnoreCase(req.email().trim()).orElse(null);
        if (user == null) {
            return Map.of(
                    "message", "If an account exists with that email, a password reset link/token has been generated.",
                    "note", "Demo mode: no email server is configured."
            );
        }
        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        user.setResetToken(token);
        user.setResetTokenExpiry(Instant.now().plus(30, ChronoUnit.MINUTES));
        userRepository.save(user);

        // Returned in demo mode so reviewers can test the full password reset flow end-to-end.
        return Map.of(
                "message", "Password reset token generated successfully (valid for 30 minutes).",
                "resetToken", token,
                "note", "In production, this token is emailed instead of returned in the API response."
        );
    }

    @Transactional
    public Map<String, String> resetPassword(ResetPasswordRequest req) {
        User user = userRepository.findByResetToken(req.token().trim().toUpperCase())
                .orElseThrow(() -> new BadRequestException("Invalid or expired password reset token."));
        if (user.getResetTokenExpiry() == null || user.getResetTokenExpiry().isBefore(Instant.now())) {
            throw new BadRequestException("This reset token has expired. Please request a new one.");
        }
        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
        return Map.of("message", "Your password has been reset. You can now sign in.");
    }

    public UserSummaryDto toSummary(User user) {
        return new UserSummaryDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name(),
                user.isActive(),
                user.getCreatedAt()
        );
    }
}
