package com.example.javaserver.grpc.server;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;

import com.example.javaserver.service.WeatherStatsCache;
import org.example.weather.DashboardServiceGrpc;
import org.example.weather.WeatherOuterClass.Empty;
import org.example.weather.WeatherOuterClass.WeatherStats;

@GrpcService
public class DashboardServiceImpl extends DashboardServiceGrpc.DashboardServiceImplBase {

    @Autowired
    private WeatherStatsCache cache;

    @Override
    public void receiveLiveUpdates(Empty request, StreamObserver<WeatherStats> responseObserver) {
        System.out.println("📡 Client connected for live updates...");
        new Thread(() -> {
            try {
                while (true) {
                    WeatherStats stats = cache.getLatest();
                    if (stats != null) {
                        responseObserver.onNext(stats);
                    }
                    Thread.sleep(3000); // تحديث كل 3 ثواني
                }
            } catch (InterruptedException e) {
                responseObserver.onError(e);
            }
        }).start();
    }

    @Override
    public void requestReport(Empty request, StreamObserver<WeatherStats> responseObserver) {
        WeatherStats stats = cache.getLatest();
        if (stats == null) {
            stats = WeatherStats.newBuilder()
                    .setAvgTemperature(0)
                    .setAvgHumidity(0)
                    .setAvgPressure(0)
                    .setSamplesCount(0)
                    .build();
        }
        responseObserver.onNext(stats);
        responseObserver.onCompleted();
    }
}
