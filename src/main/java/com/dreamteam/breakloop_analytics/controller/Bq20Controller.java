package com.dreamteam.breakloop_analytics.controller;

import com.dreamteam.breakloop_analytics.bq20.Bq20Result;
import com.dreamteam.breakloop_analytics.bq20.Bq20Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class Bq20Controller {

    private final Bq20Service bq20Service;

    public Bq20Controller(Bq20Service bq20Service) {
        this.bq20Service = bq20Service;
    }

    @GetMapping("/bq20")
    public Bq20Result getBq20() throws Exception {
        return bq20Service.compute();
    }
}
