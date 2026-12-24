package com.clipify.dto;

import lombok.Data;

@Data
public class ResetPasswordOtpResponse {
    private String email;
    private String otp;
}
