package com.dreamteam.breakloop_analytics.bq20;

/**
 * One load of a friend's profile, from users/{uid}/profileLoadEvents/{id}.
 * The uid is deliberately absent: the calculation never needs it.
 */
public record ProfileLoad(
        String source,  // "memory", "disk" or "network"
        double loadMs) { // time since the screen was opened until the profile came from that source
}
