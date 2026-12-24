package com.clipify.dto;

import lombok.Data;

import java.util.Map;

@Data
public class AdminDashboardDTO {
    private long totalUsers;
    private long totalUrls;
    private long totalClicks;
    private long totalClicksIn30Days;
    private Map<String, Long> countryAnalytics;
}
