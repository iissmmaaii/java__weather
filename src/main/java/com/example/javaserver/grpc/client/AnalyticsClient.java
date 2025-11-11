package com.example.javaserver.grpc.client;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.example.weather.WeatherOuterClass.Empty;
import org.example.weather.WeatherOuterClass.WeatherStats;
import org.example.weather.AnalyticsServiceGrpc;

import java.util.function.Consumer;

public class AnalyticsClient {

    private final ManagedChannel channel;
    private final AnalyticsServiceGrpc.AnalyticsServiceBlockingStub blockingStub;
    private final AnalyticsServiceGrpc.AnalyticsServiceStub asyncStub;

    public AnalyticsClient(String host, int port) {
        this.channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();
        this.blockingStub = AnalyticsServiceGrpc.newBlockingStub(channel);
        this.asyncStub = AnalyticsServiceGrpc.newStub(channel);
    }

    public void streamAnalytics(Consumer<WeatherStats> onUpdate) {
        new Thread(() -> {
            blockingStub.streamAnalytics(Empty.getDefaultInstance())
                    .forEachRemaining(onUpdate);
        }).start();
    }

    public WeatherStats getLastReport() {
        try {
            return blockingStub.getLastReport(Empty.getDefaultInstance());
        } catch (Exception e) {
            System.err.println("Error fetching report: " + e.getMessage());
            return null;
        }
    }

    public void shutdown() {
        channel.shutdown();
    }
}
