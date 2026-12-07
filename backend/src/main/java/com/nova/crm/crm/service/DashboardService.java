package com.nova.crm.crm.service;

import com.nova.crm.crm.entity.Customer;
import com.nova.crm.crm.entity.Followup;
import com.nova.crm.crm.entity.Lead;
import com.nova.crm.crm.mapper.DashboardMapper;
import com.nova.crm.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final DashboardMapper dashboardMapper;
    private final RefDataService refDataService;

    public Map<String, Object> overview() {
        Long ownerId = SecurityUtils.allScope() ? null : SecurityUtils.userId();
        long won = dashboardMapper.countWon(ownerId);
        long lost = dashboardMapper.countLost(ownerId);
        double winRate = won + lost == 0 ? 0 : BigDecimal.valueOf(won * 100.0 / (won + lost))
                .setScale(1, RoundingMode.HALF_UP).doubleValue();

        Map<String, Object> kpi = new LinkedHashMap<>();
        kpi.put("customerTotal", dashboardMapper.countCustomers(ownerId));
        kpi.put("customerNewMonth", dashboardMapper.countNewCustomersMonth(ownerId));
        kpi.put("leadTotal", dashboardMapper.countLeads(ownerId));
        kpi.put("leadFollowing", dashboardMapper.countFollowingLeads(ownerId));
        kpi.put("opportunityOpenAmount", dashboardMapper.openOpportunityAmount(ownerId));
        kpi.put("opportunityWonMonth", dashboardMapper.wonAmountMonth(ownerId));
        kpi.put("paymentReceivedMonth", dashboardMapper.receivedAmountMonth(ownerId));
        kpi.put("paymentPendingAmount", dashboardMapper.pendingPaymentAmount(ownerId));
        kpi.put("paymentOverdueCount", dashboardMapper.countOverduePayments(ownerId));
        kpi.put("winRate", winRate);
        kpi.put("wonCount", won);

        List<Map<String, Object>> funnel = dashboardMapper.funnel(ownerId).stream()
                .<Map<String, Object>>map(row -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("stage", ((Number) row.get("stage")).intValue());
                    item.put("count", ((Number) row.get("cnt")).longValue());
                    item.put("amount", row.get("amt"));
                    return item;
                }).toList();

        Map<String, Long> customerTrend = toCountMap(dashboardMapper.trendCustomers(ownerId));
        Map<String, BigDecimal> wonTrend = toAmountMap(dashboardMapper.trendWon(ownerId));
        Map<String, BigDecimal> receivedTrend = toAmountMap(dashboardMapper.trendReceived(ownerId));
        List<Map<String, Object>> trend = new ArrayList<>();
        YearMonth current = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            YearMonth month = current.minusMonths(i);
            String key = month.toString();
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("month", key);
            item.put("newCustomers", customerTrend.getOrDefault(key, 0L));
            item.put("wonAmount", wonTrend.getOrDefault(key, BigDecimal.ZERO));
            item.put("receivedAmount", receivedTrend.getOrDefault(key, BigDecimal.ZERO));
            trend.add(item);
        }

        List<Map<String, Object>> sourceDist = dashboardMapper.sourceDist(ownerId).stream()
                .<Map<String, Object>>map(row -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("name", row.get("name"));
                    item.put("value", ((Number) row.get("value")).longValue());
                    return item;
                }).toList();

        List<Map<String, Object>> ranking = dashboardMapper.ranking(ownerId).stream()
                .<Map<String, Object>>map(row -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("ownerId", ((Number) row.get("ownerId")).longValue());
                    item.put("dealCount", ((Number) row.get("dealCount")).longValue());
                    item.put("wonAmount", row.get("wonAmount"));
                    return item;
                }).toList();

        List<Followup> todos = dashboardMapper.todoFollowups(ownerId);
        List<Followup> recent = dashboardMapper.recentFollowups(ownerId);
        enrichFollowups(todos);
        enrichFollowups(recent);
        Set<Long> ownerIds = ranking.stream()
                .map(r -> (Long) r.get("ownerId")).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> userNames = refDataService.userNames(ownerIds);
        ranking.forEach(r -> r.put("ownerName", userNames.get(r.get("ownerId"))));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("kpi", kpi);
        data.put("funnel", funnel);
        data.put("trend", trend);
        data.put("sourceDist", sourceDist);
        data.put("ranking", ranking);
        data.put("todos", todos);
        data.put("recentFollowups", recent);
        return data;
    }

    private void enrichFollowups(List<Followup> followups) {
        Map<Long, Customer> customers = refDataService.customers(followups.stream()
                .map(Followup::getCustomerId).filter(Objects::nonNull).collect(Collectors.toSet()));
        Map<Long, Lead> leads = refDataService.leads(followups.stream()
                .map(Followup::getLeadId).filter(Objects::nonNull).collect(Collectors.toSet()));
        Map<Long, String> users = refDataService.userNames(followups.stream()
                .map(Followup::getOwnerId).filter(Objects::nonNull).collect(Collectors.toSet()));
        followups.forEach(f -> {
            Customer customer = customers.get(f.getCustomerId());
            f.setCustomerName(customer == null ? null : customer.getName());
            Lead lead = leads.get(f.getLeadId());
            f.setLeadName(lead == null ? null : lead.getName());
            f.setOwnerName(users.get(f.getOwnerId()));
        });
    }

    private Map<String, Long> toCountMap(List<Map<String, Object>> rows) {
        Map<String, Long> map = new HashMap<>();
        rows.forEach(row -> map.put(String.valueOf(row.get("ym")), ((Number) row.get("cnt")).longValue()));
        return map;
    }

    private Map<String, BigDecimal> toAmountMap(List<Map<String, Object>> rows) {
        Map<String, BigDecimal> map = new HashMap<>();
        rows.forEach(row -> map.put(String.valueOf(row.get("ym")), (BigDecimal) row.get("amt")));
        return map;
    }
}