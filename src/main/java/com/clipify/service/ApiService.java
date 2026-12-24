package com.clipify.service;

import com.clipify.dto.ApiKeyResponseDto;
import com.clipify.model.API_User;
import com.clipify.model.Status;
import com.clipify.model.User;
import com.clipify.repo.API_UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.keygen.Base64StringKeyGenerator;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class ApiService {
    private final API_UserRepository apiUserRepository;

    public ApiKeyResponseDto generateApi_key(User authenticatedUser) {
        String apiKey = "clipify/" + new Base64StringKeyGenerator(32).generateKey();
        API_User apiUser = new API_User();
        apiUser.setUser(authenticatedUser);
        apiUser.setStatus(Status.ACTIVE);
        apiUser.setCreatedAt(LocalDateTime.now());
        authenticatedUser.setApiUser(apiUser);

        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] hash = messageDigest.digest(apiKey.getBytes(StandardCharsets.UTF_8));
            apiUser.setApiKey(HexFormat.of().formatHex(hash));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }

        apiUserRepository.save(apiUser);
        ApiKeyResponseDto apiKeyResponseDto = new ApiKeyResponseDto();
        apiKeyResponseDto.setApiKey(apiKey);
        return apiKeyResponseDto;
    }
}
