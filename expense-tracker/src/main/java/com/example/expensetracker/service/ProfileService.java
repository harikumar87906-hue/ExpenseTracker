package com.example.expensetracker.service;

import java.util.Map;
import java.util.UUID;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.expensetracker.dto.AuthDTO;
import com.example.expensetracker.dto.ProfileDTO;
import com.example.expensetracker.entity.ProfileEntity;
import com.example.expensetracker.repository.ProfileRepository;
import com.example.expensetracker.util.JwtUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProfileService {
	
	private final PasswordEncoder passwordEncoder;
	private final ProfileRepository profileRepository;
	private final EmailService emailService;
	private final AuthenticationManager authenticationManager;
	private final JwtUtil jwtUtil;
	
	public ProfileDTO registerProfile(ProfileDTO profileDTO) {
		ProfileEntity profileEntity = toEntity(profileDTO);
		profileEntity.setActivationToken(UUID.randomUUID().toString());
		profileEntity = profileRepository.save(profileEntity);
		//send activation email 
		String activationLink = "http://localhost:8080/api/v1.0/activate?token=" + profileEntity.getActivationToken();
		String subject = "Activate Your Expense Tracker Account";
		String body = "Click on the following link to activate your account: " + activationLink;
		emailService.sendEmail(profileEntity.getEmail(), subject, body);
		return toDTO(profileEntity);
	}

	public ProfileEntity toEntity(ProfileDTO profileDTO) {
		return ProfileEntity.builder()
				.id(profileDTO.getId())
				.fullName(profileDTO.getFullName())
				.email(profileDTO.getEmail())
				.password(passwordEncoder.encode(profileDTO.getPassword()))
				.profileImageUrl(profileDTO.getProfileImageUrl())
				.createdAt(profileDTO.getCreatedAt())
				.updatedAt(profileDTO.getUpdatedAt()).build();
	}
	
	public ProfileDTO toDTO(ProfileEntity profileEntity) {
		return ProfileDTO.builder()
				.id(profileEntity.getId())
				.fullName(profileEntity.getFullName())
				.email(profileEntity.getEmail())
				.password(profileEntity.getPassword())
				.profileImageUrl(profileEntity.getProfileImageUrl())
				.createdAt(profileEntity.getCreatedAt())
				.updatedAt(profileEntity.getUpdatedAt())
				.build();
	}
	
	public boolean activateProfile(String token) {
		return profileRepository.findByActivationToken(token)
				.map(profile -> {
					profile.setIsActive(true);
					profileRepository.save(profile);
					return true;
		})
		.orElse(false);
	}
	
	public boolean isAccountActive(String email) {
        return profileRepository.findByEmail(email)
                .map(ProfileEntity::getIsActive)
                .orElse(false);
    }
	
	public ProfileEntity getCurrentProfile() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		return profileRepository.findByEmail(authentication.getName())
				.orElseThrow(() -> new RuntimeException("Profile not found for email: " + authentication.getName()));
	}
	
	public ProfileDTO getPublicProfile(String email) {
		ProfileEntity currentUser = null;
		if (email == null) {
			currentUser = getCurrentProfile();
		} else {
			currentUser = profileRepository.findByEmail(email)
					.orElseThrow(() -> new RuntimeException("Profile not found for email: " + email));
		}
		return ProfileDTO.builder()
				.id(currentUser.getId())
				.fullName(currentUser.getFullName())
				.email(currentUser.getEmail())
				.profileImageUrl(currentUser.getProfileImageUrl())
				.createdAt(currentUser.getCreatedAt())
				.updatedAt(currentUser.getUpdatedAt())
				.build();
	}
	
	public Map<String, Object> authenticateAndGenerateToken(AuthDTO authDTO) {
		try {
			authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authDTO.getEmail(), authDTO.getPassword()));
			//Generate JWT token
			String token = jwtUtil.generateToken(authDTO.getEmail());
			return Map.of("token",token, "user", getPublicProfile(authDTO.getEmail()));
		} catch (Exception e) {
			// TODO: handle exception
			throw new RuntimeException("Invalid email or password");
		}
	}
}
