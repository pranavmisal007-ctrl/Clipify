package com.clipify.service;

import com.clipify.model.Browsers;
import com.clipify.model.ClickAnalytics;
import com.clipify.repo.ClickAnalyticsRepository;
import com.clipify.repo.UrlRepository;
import com.maxmind.geoip2.DatabaseReader;
import com.maxmind.geoip2.model.CityResponse;
import com.maxmind.geoip2.record.City;
import com.maxmind.geoip2.record.Country;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.net.InetAddress;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class LogAnalyticsAsyncService {
    private final ClickAnalyticsRepository clickAnalyticsRepository;
    private final UrlRepository urlRepository;
    private final DatabaseReader databaseReader;

    @Async("taskExecutor")
    public void logAnalyticsAsync(Long urlId, Browsers browser, String device, LocalDateTime clickedAt, String ip) {
        String countryName = "Unknown";
        String cityName = "Unknown";

        try {
            if (ip != null && !ip.isBlank()) {
                InetAddress ipAddress = InetAddress.getByName(ip.trim());
                CityResponse response = databaseReader.city(ipAddress);

                Country country = response.getCountry();
                City city = response.getCity();

                if (country != null && country.getName() != null) {
                    countryName = country.getName();
                }
                if (city != null && city.getName() != null) {
                    cityName = city.getName();
                }
            }
        } catch (Exception e) {
            log.warn("Could not resolve location for IP '{}': {}", ip, e.getMessage());
        }

        try {
            log.info("Processing analytics on thread: {}", Thread.currentThread().getName());
            ClickAnalytics clickAnalytics = new ClickAnalytics();
            clickAnalytics.setUrl(urlRepository.getReferenceById(urlId));
            clickAnalytics.setBrowser(browser);
            clickAnalytics.setDevice(device);
            clickAnalytics.setClickedAt(clickedAt);
            clickAnalytics.setCity(cityName);
            clickAnalytics.setCountry(countryName);
            clickAnalyticsRepository.save(clickAnalytics);
            log.info("Click analytics saved successfully for urlId: {}", urlId);
        } catch (Exception e) {
            log.error("Failed to save async analytics for urlId: {}", urlId, e);
        }
    }
}
