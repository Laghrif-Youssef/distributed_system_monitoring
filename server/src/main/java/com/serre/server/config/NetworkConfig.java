package com.serre.server.config;

import com.serre.common.model.ThresholdConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NetworkConfig {

    @Value("${serre.udp.port:9876}")
    private int udpPort;

    @Value("${serre.tcp.port:9877}")
    private int tcpPort;

    @Value("${serre.tcp.pool-size:10}")
    private int tcpPoolSize;

    @Bean
    public ThresholdConfig thresholdConfig(
            @Value("${serre.threshold.temp-min:10.0}") double tempMin,
            @Value("${serre.threshold.temp-max:32.0}") double tempMax,
            @Value("${serre.threshold.hum-air-min:35.0}") double humAirMin,
            @Value("${serre.threshold.hum-air-max:85.0}") double humAirMax,
            @Value("${serre.threshold.hum-sol-min:25.0}") double humSolMin,
            @Value("${serre.threshold.hum-sol-max:80.0}") double humSolMax) {
        return new ThresholdConfig(tempMin, tempMax, humAirMin, humAirMax, humSolMin, humSolMax);
    }

    public int getUdpPort() { return udpPort; }
    public int getTcpPort() { return tcpPort; }
    public int getTcpPoolSize() { return tcpPoolSize; }
}
