package com.example.javaserver.controller;

import com.example.javaserver.grpc.client.AnalyticsClient;
import com.example.javaserver.service.WeatherStatsCache;
import org.example.weather.WeatherOuterClass.Empty;
import org.example.weather.WeatherOuterClass.WeatherStats;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.annotation.PostConstruct;

@Controller
public class DashboardController {

    @Autowired
    private WeatherStatsCache cache;

    private AnalyticsClient analyticsClient;

    @PostConstruct
    public void init() {
        analyticsClient = new AnalyticsClient("10.84.77.209", 5051);
        analyticsClient.streamAnalytics(cache::update); // Server streaming
    }

    @GetMapping("/")
    public String showDashboard(Model model) {
        WeatherStats stats = cache.getLatest();
        model.addAttribute("stats", stats);
        return "dashboard";
    }

    @GetMapping("/report")
    public String getManualReport(Model model) {
        WeatherStats stats = analyticsClient.getLastReport(); // Unary RPC
        model.addAttribute("stats", stats);
        return "dashboard";
    }
}
