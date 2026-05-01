package com.ordersystem.service;

import com.ordersystem.dto.AnalysisDto;
import com.ordersystem.model.Order;
import com.ordersystem.model.PaymentStatus;
import com.ordersystem.repository.OrderRepository;
import com.ordersystem.websocket.OrderWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RealTimeDataService {

    private static final Logger logger = LoggerFactory.getLogger(RealTimeDataService.class);
    private static final String REDIS_KEY_REAL_TIME_DATA = "order:realtime:data";
    private static final String REDIS_KEY_SALES_TREND = "order:sales:trend";
    private static final String REDIS_KEY_ORDER_COUNT = "order:count";

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private OrderWebSocketHandler webSocketHandler;

    // 定时更新实时数据，每5秒更新一次
    @Scheduled(fixedRate = 5000)
    public void updateRealTimeData() {
        logger.debug("开始更新实时数据");
        
        // 获取今天的订单
        LocalDateTime todayStart = LocalDateTime.now().with(LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.now();
        List<Order> todayOrders = orderRepository.findByCreatedAtBetween(todayStart, todayEnd);

        // 计算今日销售额
        BigDecimal todaySales = todayOrders.stream()
                .filter(order -> order.getPaymentStatus() == PaymentStatus.PAID)
                .map(Order::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 计算今日订单数
        long todayOrderCount = todayOrders.size();

        // 计算今日活跃用户数
        long todayActiveUsers = todayOrders.stream()
                .map(Order::getId)
                .distinct()
                .count();

        // 计算今日平均订单金额
        BigDecimal averageOrderAmountToday = todayOrderCount > 0 ? todaySales.divide(BigDecimal.valueOf(todayOrderCount), 2, BigDecimal.ROUND_HALF_UP) : BigDecimal.ZERO;

        // 今日订单状态分布
        Map<String, Long> orderCountByStatusToday = todayOrders.stream()
                .collect(Collectors.groupingBy(
                        order -> order.getStatus().name(),
                        Collectors.counting()
                ));

        // 今日按小时分组的销售额
        Map<String, BigDecimal> salesByHourToday = todayOrders.stream()
                .filter(order -> order.getPaymentStatus() == PaymentStatus.PAID)
                .collect(Collectors.groupingBy(
                        order -> String.valueOf(order.getCreatedAt().getHour()),
                        Collectors.reducing(BigDecimal.ZERO, Order::getTotalPrice, BigDecimal::add)
                ));

        // 获取最近的订单
        List<AnalysisDto.RecentOrderDto> recentOrders = todayOrders.stream()
                .sorted((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt()))
                .limit(10)
                .map(order -> {
                    AnalysisDto.RecentOrderDto dto = new AnalysisDto.RecentOrderDto();
                    dto.setOrderId(order.getId());
                    dto.setTotalPrice(order.getTotalPrice());
                    dto.setStatus(order.getStatus().name());
                    dto.setCreatedAt(order.getCreatedAt().toLocalDateTime());
                    dto.setPaymentMethod(order.getPaymentMethod());
                    return dto;
                })
                .collect(Collectors.toList());

        // 构建实时分析数据
        AnalysisDto.RealTimeAnalysisDto realTimeData = new AnalysisDto.RealTimeAnalysisDto();
        realTimeData.setTodaySales(todaySales);
        realTimeData.setTodayOrders(todayOrderCount);
        realTimeData.setTodayActiveUsers(todayActiveUsers);
        realTimeData.setAverageOrderAmountToday(averageOrderAmountToday);
        realTimeData.setRecentOrders(recentOrders);
        realTimeData.setOrderCountByStatusToday(orderCountByStatusToday);
        realTimeData.setSalesByHourToday(salesByHourToday);

        // 存储到Redis
        redisTemplate.opsForValue().set(REDIS_KEY_REAL_TIME_DATA, realTimeData);

        // 更新销售趋势
        updateSalesTrend();

        // 广播实时数据更新
        broadcastRealTimeDataUpdate(realTimeData);

        logger.debug("实时数据更新完成，今日销售额: {}, 今日订单数: {}", todaySales, todayOrderCount);
    }

    // 更新销售趋势数据
    private void updateSalesTrend() {
        // 获取最近7天的订单
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        LocalDateTime todayEnd = LocalDateTime.now();
        List<Order> recentOrders = orderRepository.findByCreatedAtBetween(sevenDaysAgo, todayEnd);

        // 按日期分组的销售额
        Map<String, BigDecimal> salesByDate = recentOrders.stream()
                .filter(order -> order.getPaymentStatus() == PaymentStatus.PAID)
                .collect(Collectors.groupingBy(
                        order -> order.getCreatedAt().toLocalDate().toString(),
                        Collectors.reducing(BigDecimal.ZERO, Order::getTotalPrice, BigDecimal::add)
                ));

        // 存储到Redis
        redisTemplate.opsForValue().set(REDIS_KEY_SALES_TREND, salesByDate);
    }

    // 广播实时数据更新
    private void broadcastRealTimeDataUpdate(AnalysisDto.RealTimeAnalysisDto realTimeData) {
        Map<String, Object> data = new HashMap<>();
        data.put("todaySales", realTimeData.getTodaySales());
        data.put("todayOrders", realTimeData.getTodayOrders());
        data.put("todayActiveUsers", realTimeData.getTodayActiveUsers());
        data.put("averageOrderAmountToday", realTimeData.getAverageOrderAmountToday());
        data.put("orderCountByStatusToday", realTimeData.getOrderCountByStatusToday());
        data.put("salesByHourToday", realTimeData.getSalesByHourToday());
        data.put("recentOrders", realTimeData.getRecentOrders());

        OrderWebSocketHandler.WebSocketMessage wsMessage = new OrderWebSocketHandler.WebSocketMessage(
                "REAL_TIME_DATA_UPDATE",
                "实时数据更新",
                data
        );

        // 广播给所有连接的客户端
        webSocketHandler.broadcastRealTimeDataUpdate(wsMessage);
    }

    // 获取实时数据
    public AnalysisDto.RealTimeAnalysisDto getRealTimeData() {
        AnalysisDto.RealTimeAnalysisDto realTimeData = (AnalysisDto.RealTimeAnalysisDto) redisTemplate.opsForValue().get(REDIS_KEY_REAL_TIME_DATA);
        if (realTimeData == null) {
            // 如果Redis中没有数据，重新计算
            updateRealTimeData();
            realTimeData = (AnalysisDto.RealTimeAnalysisDto) redisTemplate.opsForValue().get(REDIS_KEY_REAL_TIME_DATA);
        }
        return realTimeData;
    }

    // 获取销售趋势
    public Map<String, BigDecimal> getSalesTrend() {
        Map<String, BigDecimal> salesTrend = (Map<String, BigDecimal>) redisTemplate.opsForValue().get(REDIS_KEY_SALES_TREND);
        if (salesTrend == null) {
            // 如果Redis中没有数据，重新计算
            updateSalesTrend();
            salesTrend = (Map<String, BigDecimal>) redisTemplate.opsForValue().get(REDIS_KEY_SALES_TREND);
        }
        return salesTrend;
    }

    // 增加订单计数
    public void incrementOrderCount() {
        redisTemplate.opsForValue().increment(REDIS_KEY_ORDER_COUNT);
    }

    // 获取订单计数
    public Long getOrderCount() {
        return redisTemplate.opsForValue().get(REDIS_KEY_ORDER_COUNT) != null ? 
                Long.valueOf(redisTemplate.opsForValue().get(REDIS_KEY_ORDER_COUNT).toString()) : 0;
    }
}