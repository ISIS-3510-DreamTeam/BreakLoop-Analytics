package com.dreamteam.breakloop_analytics.controller;

import com.dreamteam.breakloop_analytics.bq23.Bq23Result;
import com.dreamteam.breakloop_analytics.bq23.Bq23Service;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/analytics")
public class Bq23Controller {

    private final Bq23Service bq23Service;

    public Bq23Controller(Bq23Service bq23Service) {
        this.bq23Service = bq23Service;
    }

    @GetMapping(value = "/bq23", produces = MediaType.APPLICATION_JSON_VALUE)
    public Bq23Result getBq23(@RequestParam(defaultValue = "5") int minUsers,
                              @RequestParam(defaultValue = "7") int windowDays) throws Exception {
        if (minUsers < 1 || windowDays < 3 || windowDays > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "'minUsers' must be at least 1 and 'windowDays' between 3 and 30");
        }
        return bq23Service.compute(minUsers, windowDays);
    }
}