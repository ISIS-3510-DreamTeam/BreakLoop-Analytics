package com.dreamteam.breakloop_analytics.controller;

import com.dreamteam.breakloop_analytics.bq21.Bq21Result;
import com.dreamteam.breakloop_analytics.bq21.Bq21Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class Bq21Controller {

    private final Bq21Service bq21Service;

    public Bq21Controller(Bq21Service bq21Service) {
        this.bq21Service = bq21Service;
    }

    @GetMapping("/bq21")
    public Bq21Result getBq21(@RequestParam(defaultValue = "5") int minUsers) throws Exception {
        return bq21Service.compute(Math.max(1, minUsers));
    }
}