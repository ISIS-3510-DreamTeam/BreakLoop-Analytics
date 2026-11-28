
package com.dreamteam.breakloop_analytics.bq22;

import java.util.Map;

public class BQ22Result {

    private int totalUsers;
    private int totalSessions;
    private Map<String, Integer> sessionsByDay;
    private Map<String, Integer> sessionsByWeek;
    private Map<String, UserEngagement> userEngagement;

    public BQ22Result(
            int totalUsers,
            int totalSessions,
            Map<String, Integer> sessionsByDay,
            Map<String, Integer> sessionsByWeek,
            Map<String, UserEngagement> userEngagement) {

        this.totalUsers = totalUsers;
        this.totalSessions = totalSessions;
        this.sessionsByDay = sessionsByDay;
        this.sessionsByWeek = sessionsByWeek;
        this.userEngagement = userEngagement;
    }

    public int getTotalUsers() { return totalUsers; }

    public int getTotalSessions() { return totalSessions; }

    public Map<String, Integer> getSessionsByDay() { return sessionsByDay; }

    public Map<String, Integer> getSessionsByWeek() { return sessionsByWeek; }

    public Map<String, UserEngagement> getUserEngagement() { return userEngagement; }

    public static class UserEngagement {

        private int totalSessions;
        private int activeDays;
        private double averageHoursBetweenSessions;
        private String firstSession;
        private String lastSession;

        public UserEngagement(
                int totalSessions,
                int activeDays,
                double averageHoursBetweenSessions,
                String firstSession,
                String lastSession) {

            this.totalSessions = totalSessions;
            this.activeDays = activeDays;
            this.averageHoursBetweenSessions = averageHoursBetweenSessions;
            this.firstSession = firstSession;
            this.lastSession = lastSession;
        }

        public int getTotalSessions() { return totalSessions; }

        public int getActiveDays() { return activeDays; }

        public double getAverageHoursBetweenSessions() {
            return averageHoursBetweenSessions;
        }

        public String getFirstSession() { return firstSession; }

        public String getLastSession() { return lastSession; }
    }
}
