package com.dreamteam.breakloop_analytics.controller;

import com.dreamteam.breakloop_analytics.bq19.Bq19Result;
import com.dreamteam.breakloop_analytics.bq19.Bq19Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class Bq19Controller {

    private final Bq19Service bq19Service;

    public Bq19Controller(Bq19Service bq19Service) {
        this.bq19Service = bq19Service;
    }

    @GetMapping("/bq19")
    public Bq19Result getBq19() throws Exception {
        return bq19Service.compute();
    }
}
