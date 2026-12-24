package com.clipify.dto;

import com.clipify.model.Status;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class LongUrlMappingtoRedis implements Serializable {
    private Long id;
    private String shortcode;
    private String longUrl;
    private Status status;
    private LocalDateTime expiryTime;
    private Long clickCount;
    private boolean isPremium;
}
