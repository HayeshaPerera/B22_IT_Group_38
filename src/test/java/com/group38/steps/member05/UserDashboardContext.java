package com.group38.steps.member05;

import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Scenario-scoped state shared between Member 05 step classes via PicoContainer. */
public class UserDashboardContext {
    public String adminToken;
    public String clientToken;
    public String targetUsername;
    public int targetUserId;
    public Response response;
    public Response secondaryResponse;
    public Response tertiaryResponse;
    public List<String> page1Usernames;
    public List<String> page2Usernames;
    public int lowStockBefore;
    public int lowStockAfter;
    public BigDecimal revenueBefore;
    public BigDecimal revenueAfter;
    public BigDecimal expectedRevenueDelta;
    public int totalUsersBefore;
    public int activeUsersBefore;
    public int inactiveUsersBefore;
    public Map<String, Object> summarySnapshot;
}
