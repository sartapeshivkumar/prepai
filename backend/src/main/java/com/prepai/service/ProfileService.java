package com.prepai.service;

import com.prepai.dto.profile.UpdateProfileRequest;
import com.prepai.dto.profile.UserProfileDto;
import com.prepai.entity.JobRole;
import com.prepai.entity.User;
import com.prepai.entity.UserProfile;
import com.prepai.exception.ResourceNotFoundException;
import com.prepai.repository.JobRoleRepository;
import com.prepai.repository.UserProfileRepository;
import com.prepai.repository.UserRepository;
import com.prepai.util.SkillExtractor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final JobRoleRepository jobRoleRepository;
    private final AiProviderService aiProviderService;

    public ProfileService(UserRepository userRepository,
                          UserProfileRepository profileRepository,
                          JobRoleRepository jobRoleRepository,
                          AiProviderService aiProviderService) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.jobRoleRepository = jobRoleRepository;
        this.aiProviderService = aiProviderService;
    }

    @Transactional
    public UserProfileDto getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        UserProfile profile = profileRepository.findByUserId(userId)
                .orElseGet(() -> profileRepository.save(new UserProfile(user)));
        return toDto(user, profile);
    }

    @Transactional
    public UserProfileDto updateProfile(Long userId, UpdateProfileRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        UserProfile profile = profileRepository.findByUserId(userId)
                .orElseGet(() -> new UserProfile(user));

        if (req.fullName() != null && !req.fullName().isBlank()) {
            user.setFullName(req.fullName().trim());
            userRepository.save(user);
        }
        if (req.targetJobRole() != null && !req.targetJobRole().isBlank()) {
            JobRole jobRole = jobRoleRepository.findByNameIgnoreCase(req.targetJobRole().trim()).orElse(null);
            profile.setTargetJobRole(jobRole);
        }
        if (req.experienceLevel() != null) profile.setExperienceLevel(req.experienceLevel().trim());
        if (req.bio() != null) profile.setBio(req.bio().trim());
        if (req.skills() != null) profile.setSkills(req.skills().trim());
        if (req.education() != null) profile.setEducation(req.education().trim());
        if (req.githubUrl() != null) profile.setGithubUrl(req.githubUrl().trim());
        if (req.linkedinUrl() != null) profile.setLinkedinUrl(req.linkedinUrl().trim());
        if (req.dailyGoalMinutes() != null) profile.setDailyGoalMinutes(req.dailyGoalMinutes());
        if (req.themePreference() != null && (req.themePreference().equals("light") || req.themePreference().equals("dark"))) {
            profile.setThemePreference(req.themePreference());
        }
        profile = profileRepository.save(profile);
        return toDto(user, profile);
    }

    private UserProfileDto toDto(User user, UserProfile profile) {
        return new UserProfileDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name(),
                profile.getTargetJobRole() != null ? profile.getTargetJobRole().getName() : "Java Developer",
                profile.getExperienceLevel(),
                profile.getBio(),
                SkillExtractor.splitCsv(profile.getSkills()),
                profile.getEducation(),
                profile.getGithubUrl(),
                profile.getLinkedinUrl(),
                profile.getDailyGoalMinutes(),
                profile.getThemePreference(),
                aiProviderService.getActiveMode()
        );
    }
}
