package com.clipify.dto;

import com.clipify.model.Status;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class UrlResponseDto {
    private Long urlId;
    private String shortCode;
    private String longUrl;
    long clickCount;
    Status status;
    LocalDateTime expiryTime;
}
