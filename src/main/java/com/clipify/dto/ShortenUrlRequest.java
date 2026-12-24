package com.clipify.dto;

import lombok.Data;

@Data
public class ShortenUrlRequest {
    private String url;
    private int validTime;
}
