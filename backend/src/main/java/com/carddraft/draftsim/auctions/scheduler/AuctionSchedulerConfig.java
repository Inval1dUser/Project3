package com.carddraft.draftsim.auctions.scheduler;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@ConditionalOnProperty(name="auctions.scheduler.enabled", havingValue = "true")
public class AuctionSchedulerConfig {
}
