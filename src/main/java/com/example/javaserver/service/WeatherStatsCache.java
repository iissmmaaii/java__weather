package com.example.javaserver.service;

import org.example.weather.WeatherOuterClass.WeatherStats;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicReference;

@Component
public class WeatherStatsCache {
    private final AtomicReference<WeatherStats> latestStats = new AtomicReference<>();

    public void update(WeatherStats stats) {
        latestStats.set(stats);
    }

    public WeatherStats getLatest() {
        return latestStats.get();
    }
}
