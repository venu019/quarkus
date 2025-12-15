package org.auth.service;

import org.auth.dto.AddressDto;
import org.auth.dto.EmailRequest;
import org.auth.dto.KycRequest;
import org.auth.dto.UserDetailsRequest;
import org.auth.dto.UserDto;
import org.auth.entity.Address;
import org.auth.entity.User;
import org.auth.entity.UserStatus;
import org.auth.exception.ResourceNotFoundException;
import org.auth.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@ApplicationScoped
public class UserService {

    @Inject
    UserRepository userRepository;

//    @Inject
//    NotificationClient notificationClient;

    @Inject
    PasswordService passwordService; // custom service wrapping BCrypt hashing

    @Transactional
    public void generatePasswordResetToken(String email) {
        User user = userRepository.find("email", email)
                .firstResultOptional()
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email : " + email));

        String token = UUID.randomUUID().toString();
        user.setResetToken(token);
        user.setResetTokenExpiry(LocalDateTime.now().plusHours(1));
        userRepository.persist(user);

        String resetLink = "http://localhost:3000/reset-password?token=" + token;

        EmailRequest emailRequest = new EmailRequest();
        emailRequest.setTo(user.getEmail());
        emailRequest.setSubject("Password Reset");
        emailRequest.setBody("Click the link to reset your password: " + resetLink);
//        notificationClient.sendEmail(emailRequest);
    }

    @Transactional
    public boolean resetPassword(String token, String newPassword) {
        User user = userRepository.findByResetToken(token);
        if (user == null
                || user.getResetTokenExpiry() == null
                || user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            return false;
        }
        user.setPasswordHash(passwordService.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.persist(user);
        return true;
    }

    @Transactional
    public User updateUserDetails(Long userId, UserDetailsRequest request) {
        User user = userRepository.find("id", userId)
                .firstResultOptional()
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + userId));

        user.setDob(request.getDob());
        user.setGender(request.getGender());

        if (request.getAddresses() != null && !request.getAddresses().isEmpty()) {
            user.getAddresses().clear();
            for (AddressDto addressDto : request.getAddresses()) {
                Address addressEntity = new Address();
                addressEntity.setHouseNo(addressDto.getHouseNo());
                addressEntity.setVillage(addressDto.getVillage());
                addressEntity.setMandal(addressDto.getMandal());
                addressEntity.setDistrict(addressDto.getDistrict());
                addressEntity.setState(addressDto.getState());
                addressEntity.setPinCode(addressDto.getPinCode());
                user.addAddress(addressEntity);
            }
        }

        if (user.getStatus() == UserStatus.AWAITING_DETAILS) {
            boolean hasAllUserDetails =
                    user.getDob() != null
                            && user.getGender() != null
                            && !user.getAddresses().isEmpty();

            boolean hasKycDetails =
                    user.getAadharNo() != null
                            && user.getPanNo() != null;

            if (hasAllUserDetails && hasKycDetails) {
                user.setStatus(UserStatus.ACTIVE);
            } else if (hasAllUserDetails) {
                user.setStatus(UserStatus.AWAITING_KYC);
            }
        }

        // No persist call needed for updates; entity is managed in @Transactional
        return user;
    }


    @Transactional
    public User completeKyc(Long userId, KycRequest request) {
        User user = userRepository.find("id", userId)
                .firstResultOptional()
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + userId));

        user.setAadharNo(request.getAadharNo());
        user.setPanNo(request.getPanNo());

        if (user.getStatus() == UserStatus.AWAITING_KYC) {
            boolean hasAllUserDetails =
                    user.getDob() != null
                            && user.getGender() != null
                            && !user.getAddresses().isEmpty();
            boolean hasAllKycDetails =
                    user.getAadharNo() != null
                            && user.getPanNo() != null;

            if (hasAllUserDetails && hasAllKycDetails) {
                user.setStatus(UserStatus.ACTIVE);
            }
        }

        // entity is managed; changes are flushed at transaction commit
        return user;
    }

    public List<UserDto> getAllUsers() {
        List<User> users = userRepository.findAll().list();
        return users.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public User findUserById(Long userId) {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        return user;
    }

    public List<User> getUsersByIds(List<Long> userIds) {
        return userRepository.findByIds(userIds);
    }

    private UserDto convertToDto(User user) {
        UserDto userDto = new UserDto();

        userDto.setId(user.getId());
        userDto.setUsername(user.getUsername());
        userDto.setEmail(user.getEmail());
        userDto.setPhoneNo(user.getPhoneNo());
        userDto.setAadharNo(user.getAadharNo());
        userDto.setPanNo(user.getPanNo());
        userDto.setGender(user.getGender());

        if (user.getDob() != null) {
            userDto.setDob(
                    user.getDob()
                            .toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
            );
        }

        if (user.getRole() != null) {
            userDto.setRole(user.getRole());
        }

        if (user.getStatus() != null) {
            userDto.setStatus(user.getStatus());
        }

        return userDto;
    }
    public User findByEmail(String email) {
        return userRepository.find("email", email)
                .firstResultOptional()
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with email: " + email));
    }
}
