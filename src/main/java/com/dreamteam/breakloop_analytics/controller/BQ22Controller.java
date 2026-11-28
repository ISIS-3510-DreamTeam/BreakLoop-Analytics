
package com.dreamteam.breakloop_analytics.controller;

import com.dreamteam.breakloop_analytics.bq22.BQ22Result;
import com.dreamteam.breakloop_analytics.bq22.BQ22Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics/bq22")
public class BQ22Controller {

    private final BQ22Service service;

    public BQ22Controller(BQ22Service service) {
        this.service = service;
    }

    @GetMapping
    public BQ22Result getAnalytics() {
        return service.getAnalysis();
    }
}
