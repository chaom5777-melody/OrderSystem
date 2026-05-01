package com.ordersystem.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.List;

public class AnalysisDto {

    // 销售分析DTO
    public static class SalesAnalysisDto {
        private BigDecimal totalSales;
        private long orderCount;
        private BigDecimal averageOrderAmount;
        private Map<String, BigDecimal> salesByDate;
        private Map<String, BigDecimal> salesByPaymentMethod;
        private Map<String, BigDecimal> salesByProductCategory;
        private Map<String, Long> orderCountByHour;
        private Map<String, Long> orderStatusDistribution;
        private BigDecimal refundAmount;
        private double refundRate;

        // Getters and setters
        public BigDecimal getTotalSales() {
            return totalSales;
        }

        public void setTotalSales(BigDecimal totalSales) {
            this.totalSales = totalSales;
        }

        public long getOrderCount() {
            return orderCount;
        }

        public void setOrderCount(long orderCount) {
            this.orderCount = orderCount;
        }

        public BigDecimal getAverageOrderAmount() {
            return averageOrderAmount;
        }

        public void setAverageOrderAmount(BigDecimal averageOrderAmount) {
            this.averageOrderAmount = averageOrderAmount;
        }

        public Map<String, BigDecimal> getSalesByDate() {
            return salesByDate;
        }

        public void setSalesByDate(Map<String, BigDecimal> salesByDate) {
            this.salesByDate = salesByDate;
        }

        public Map<String, BigDecimal> getSalesByPaymentMethod() {
            return salesByPaymentMethod;
        }

        public void setSalesByPaymentMethod(Map<String, BigDecimal> salesByPaymentMethod) {
            this.salesByPaymentMethod = salesByPaymentMethod;
        }

        public Map<String, BigDecimal> getSalesByProductCategory() {
            return salesByProductCategory;
        }

        public void setSalesByProductCategory(Map<String, BigDecimal> salesByProductCategory) {
            this.salesByProductCategory = salesByProductCategory;
        }

        public Map<String, Long> getOrderCountByHour() {
            return orderCountByHour;
        }

        public void setOrderCountByHour(Map<String, Long> orderCountByHour) {
            this.orderCountByHour = orderCountByHour;
        }

        public Map<String, Long> getOrderStatusDistribution() {
            return orderStatusDistribution;
        }

        public void setOrderStatusDistribution(Map<String, Long> orderStatusDistribution) {
            this.orderStatusDistribution = orderStatusDistribution;
        }

        public BigDecimal getRefundAmount() {
            return refundAmount;
        }

        public void setRefundAmount(BigDecimal refundAmount) {
            this.refundAmount = refundAmount;
        }

        public double getRefundRate() {
            return refundRate;
        }

        public void setRefundRate(double refundRate) {
            this.refundRate = refundRate;
        }
    }

    // 用户行为分析DTO
    public static class UserBehaviorAnalysisDto {
        private long activeUserCount;
        private long newUserCount;
        private double repurchaseRate;
        private double averageOrderCountPerUser;
        private BigDecimal averageSpendingPerUser;
        private Map<String, Long> userRegistrationByDate;
        private Map<String, Long> userActivityByHour;
        private List<UserSegmentDto> userSegments;
        private double customerRetentionRate;

        // Getters and setters
        public long getActiveUserCount() {
            return activeUserCount;
        }

        public void setActiveUserCount(long activeUserCount) {
            this.activeUserCount = activeUserCount;
        }

        public long getNewUserCount() {
            return newUserCount;
        }

        public void setNewUserCount(long newUserCount) {
            this.newUserCount = newUserCount;
        }

        public double getRepurchaseRate() {
            return repurchaseRate;
        }

        public void setRepurchaseRate(double repurchaseRate) {
            this.repurchaseRate = repurchaseRate;
        }

        public double getAverageOrderCountPerUser() {
            return averageOrderCountPerUser;
        }

        public void setAverageOrderCountPerUser(double averageOrderCountPerUser) {
            this.averageOrderCountPerUser = averageOrderCountPerUser;
        }

        public BigDecimal getAverageSpendingPerUser() {
            return averageSpendingPerUser;
        }

        public void setAverageSpendingPerUser(BigDecimal averageSpendingPerUser) {
            this.averageSpendingPerUser = averageSpendingPerUser;
        }

        public Map<String, Long> getUserRegistrationByDate() {
            return userRegistrationByDate;
        }

        public void setUserRegistrationByDate(Map<String, Long> userRegistrationByDate) {
            this.userRegistrationByDate = userRegistrationByDate;
        }

        public Map<String, Long> getUserActivityByHour() {
            return userActivityByHour;
        }

        public void setUserActivityByHour(Map<String, Long> userActivityByHour) {
            this.userActivityByHour = userActivityByHour;
        }

        public List<UserSegmentDto> getUserSegments() {
            return userSegments;
        }

        public void setUserSegments(List<UserSegmentDto> userSegments) {
            this.userSegments = userSegments;
        }

        public double getCustomerRetentionRate() {
            return customerRetentionRate;
        }

        public void setCustomerRetentionRate(double customerRetentionRate) {
            this.customerRetentionRate = customerRetentionRate;
        }
    }

    // 用户分群DTO
    public static class UserSegmentDto {
        private String segmentName;
        private long userCount;
        private BigDecimal averageSpending;
        private double repurchaseRate;

        // Getters and setters
        public String getSegmentName() {
            return segmentName;
        }

        public void setSegmentName(String segmentName) {
            this.segmentName = segmentName;
        }

        public long getUserCount() {
            return userCount;
        }

        public void setUserCount(long userCount) {
            this.userCount = userCount;
        }

        public BigDecimal getAverageSpending() {
            return averageSpending;
        }

        public void setAverageSpending(BigDecimal averageSpending) {
            this.averageSpending = averageSpending;
        }

        public double getRepurchaseRate() {
            return repurchaseRate;
        }

        public void setRepurchaseRate(double repurchaseRate) {
            this.repurchaseRate = repurchaseRate;
        }
    }

    // 产品分析DTO
    public static class ProductAnalysisDto {
        private List<ProductPerformanceDto> topSellingProducts;
        private List<ProductPerformanceDto> topRatedProducts;
        private List<ProductPerformanceDto> mostViewedProducts;
        private Map<String, BigDecimal> salesByCategory;
        private Map<String, Long> productCountByCategory;
        private Map<String, Double> averageRatingByCategory;
        private List<ProductTrendDto> productSalesTrends;

        // Getters and setters
        public List<ProductPerformanceDto> getTopSellingProducts() {
            return topSellingProducts;
        }

        public void setTopSellingProducts(List<ProductPerformanceDto> topSellingProducts) {
            this.topSellingProducts = topSellingProducts;
        }

        public List<ProductPerformanceDto> getTopRatedProducts() {
            return topRatedProducts;
        }

        public void setTopRatedProducts(List<ProductPerformanceDto> topRatedProducts) {
            this.topRatedProducts = topRatedProducts;
        }

        public List<ProductPerformanceDto> getMostViewedProducts() {
            return mostViewedProducts;
        }

        public void setMostViewedProducts(List<ProductPerformanceDto> mostViewedProducts) {
            this.mostViewedProducts = mostViewedProducts;
        }

        public Map<String, BigDecimal> getSalesByCategory() {
            return salesByCategory;
        }

        public void setSalesByCategory(Map<String, BigDecimal> salesByCategory) {
            this.salesByCategory = salesByCategory;
        }

        public Map<String, Long> getProductCountByCategory() {
            return productCountByCategory;
        }

        public void setProductCountByCategory(Map<String, Long> productCountByCategory) {
            this.productCountByCategory = productCountByCategory;
        }

        public Map<String, Double> getAverageRatingByCategory() {
            return averageRatingByCategory;
        }

        public void setAverageRatingByCategory(Map<String, Double> averageRatingByCategory) {
            this.averageRatingByCategory = averageRatingByCategory;
        }

        public List<ProductTrendDto> getProductSalesTrends() {
            return productSalesTrends;
        }

        public void setProductSalesTrends(List<ProductTrendDto> productSalesTrends) {
            this.productSalesTrends = productSalesTrends;
        }
    }

    // 产品性能DTO
    public static class ProductPerformanceDto {
        private Long productId;
        private String productName;
        private BigDecimal totalSales;
        private long salesCount;
        private double averageRating;
        private long commentCount;

        // Getters and setters
        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public BigDecimal getTotalSales() {
            return totalSales;
        }

        public void setTotalSales(BigDecimal totalSales) {
            this.totalSales = totalSales;
        }

        public long getSalesCount() {
            return salesCount;
        }

        public void setSalesCount(long salesCount) {
            this.salesCount = salesCount;
        }

        public double getAverageRating() {
            return averageRating;
        }

        public void setAverageRating(double averageRating) {
            this.averageRating = averageRating;
        }

        public long getCommentCount() {
            return commentCount;
        }

        public void setCommentCount(long commentCount) {
            this.commentCount = commentCount;
        }
    }

    // 产品趋势DTO
    public static class ProductTrendDto {
        private String productName;
        private Map<String, BigDecimal> salesByDate;

        // Getters and setters
        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public Map<String, BigDecimal> getSalesByDate() {
            return salesByDate;
        }

        public void setSalesByDate(Map<String, BigDecimal> salesByDate) {
            this.salesByDate = salesByDate;
        }
    }

    // 退款分析DTO
    public static class RefundAnalysisDto {
        private long totalRefundRequests;
        private double refundRequestRate;
        private BigDecimal totalRefundAmount;
        private Map<String, Long> refundReasons;
        private Map<String, Long> refundStatusDistribution;
        private Map<String, BigDecimal> refundAmountByDate;
        private Map<String, Double> refundRateByPaymentMethod;

        // Getters and setters
        public long getTotalRefundRequests() {
            return totalRefundRequests;
        }

        public void setTotalRefundRequests(long totalRefundRequests) {
            this.totalRefundRequests = totalRefundRequests;
        }

        public double getRefundRequestRate() {
            return refundRequestRate;
        }

        public void setRefundRequestRate(double refundRequestRate) {
            this.refundRequestRate = refundRequestRate;
        }

        public BigDecimal getTotalRefundAmount() {
            return totalRefundAmount;
        }

        public void setTotalRefundAmount(BigDecimal totalRefundAmount) {
            this.totalRefundAmount = totalRefundAmount;
        }

        public Map<String, Long> getRefundReasons() {
            return refundReasons;
        }

        public void setRefundReasons(Map<String, Long> refundReasons) {
            this.refundReasons = refundReasons;
        }

        public Map<String, Long> getRefundStatusDistribution() {
            return refundStatusDistribution;
        }

        public void setRefundStatusDistribution(Map<String, Long> refundStatusDistribution) {
            this.refundStatusDistribution = refundStatusDistribution;
        }

        public Map<String, BigDecimal> getRefundAmountByDate() {
            return refundAmountByDate;
        }

        public void setRefundAmountByDate(Map<String, BigDecimal> refundAmountByDate) {
            this.refundAmountByDate = refundAmountByDate;
        }

        public Map<String, Double> getRefundRateByPaymentMethod() {
            return refundRateByPaymentMethod;
        }

        public void setRefundRateByPaymentMethod(Map<String, Double> refundRateByPaymentMethod) {
            this.refundRateByPaymentMethod = refundRateByPaymentMethod;
        }
    }

    // 实时分析DTO
    public static class RealTimeAnalysisDto {
        private BigDecimal todaySales;
        private long todayOrders;
        private long todayActiveUsers;
        private BigDecimal averageOrderAmountToday;
        private List<RecentOrderDto> recentOrders;
        private Map<String, Long> orderCountByStatusToday;
        private Map<String, BigDecimal> salesByHourToday;

        // Getters and setters
        public BigDecimal getTodaySales() {
            return todaySales;
        }

        public void setTodaySales(BigDecimal todaySales) {
            this.todaySales = todaySales;
        }

        public long getTodayOrders() {
            return todayOrders;
        }

        public void setTodayOrders(long todayOrders) {
            this.todayOrders = todayOrders;
        }

        public long getTodayActiveUsers() {
            return todayActiveUsers;
        }

        public void setTodayActiveUsers(long todayActiveUsers) {
            this.todayActiveUsers = todayActiveUsers;
        }

        public BigDecimal getAverageOrderAmountToday() {
            return averageOrderAmountToday;
        }

        public void setAverageOrderAmountToday(BigDecimal averageOrderAmountToday) {
            this.averageOrderAmountToday = averageOrderAmountToday;
        }

        public List<RecentOrderDto> getRecentOrders() {
            return recentOrders;
        }

        public void setRecentOrders(List<RecentOrderDto> recentOrders) {
            this.recentOrders = recentOrders;
        }

        public Map<String, Long> getOrderCountByStatusToday() {
            return orderCountByStatusToday;
        }

        public void setOrderCountByStatusToday(Map<String, Long> orderCountByStatusToday) {
            this.orderCountByStatusToday = orderCountByStatusToday;
        }

        public Map<String, BigDecimal> getSalesByHourToday() {
            return salesByHourToday;
        }

        public void setSalesByHourToday(Map<String, BigDecimal> salesByHourToday) {
            this.salesByHourToday = salesByHourToday;
        }
    }

    // 最近订单DTO
    public static class RecentOrderDto {
        private Long orderId;
        private BigDecimal totalPrice;
        private String status;
        private LocalDateTime createdAt;
        private String paymentMethod;

        // Getters and setters
        public Long getOrderId() {
            return orderId;
        }

        public void setOrderId(Long orderId) {
            this.orderId = orderId;
        }

        public BigDecimal getTotalPrice() {
            return totalPrice;
        }

        public void setTotalPrice(BigDecimal totalPrice) {
            this.totalPrice = totalPrice;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
        }

        public String getPaymentMethod() {
            return paymentMethod;
        }

        public void setPaymentMethod(String paymentMethod) {
            this.paymentMethod = paymentMethod;
        }
    }

    // 详细报表DTO
    public static class DetailedReportDto {
        private String reportName;
        private LocalDateTime generatedAt;
        private Map<String, Object> summary;
        private List<Map<String, Object>> details;

        // Getters and setters
        public String getReportName() {
            return reportName;
        }

        public void setReportName(String reportName) {
            this.reportName = reportName;
        }

        public LocalDateTime getGeneratedAt() {
            return generatedAt;
        }

        public void setGeneratedAt(LocalDateTime generatedAt) {
            this.generatedAt = generatedAt;
        }

        public Map<String, Object> getSummary() {
            return summary;
        }

        public void setSummary(Map<String, Object> summary) {
            this.summary = summary;
        }

        public List<Map<String, Object>> getDetails() {
            return details;
        }

        public void setDetails(List<Map<String, Object>> details) {
            this.details = details;
        }
    }

    // 销售报表DTO
    public static class SalesReportDto {
        private String period;
        private BigDecimal totalSales;
        private long totalOrders;
        private BigDecimal averageOrderAmount;
        private Map<String, BigDecimal> salesByCategory;
        private Map<String, Long> orderCountByStatus;
        private List<TopProductDto> topProducts;

        // Getters and setters
        public String getPeriod() {
            return period;
        }

        public void setPeriod(String period) {
            this.period = period;
        }

        public BigDecimal getTotalSales() {
            return totalSales;
        }

        public void setTotalSales(BigDecimal totalSales) {
            this.totalSales = totalSales;
        }

        public long getTotalOrders() {
            return totalOrders;
        }

        public void setTotalOrders(long totalOrders) {
            this.totalOrders = totalOrders;
        }

        public BigDecimal getAverageOrderAmount() {
            return averageOrderAmount;
        }

        public void setAverageOrderAmount(BigDecimal averageOrderAmount) {
            this.averageOrderAmount = averageOrderAmount;
        }

        public Map<String, BigDecimal> getSalesByCategory() {
            return salesByCategory;
        }

        public void setSalesByCategory(Map<String, BigDecimal> salesByCategory) {
            this.salesByCategory = salesByCategory;
        }

        public Map<String, Long> getOrderCountByStatus() {
            return orderCountByStatus;
        }

        public void setOrderCountByStatus(Map<String, Long> orderCountByStatus) {
            this.orderCountByStatus = orderCountByStatus;
        }

        public List<TopProductDto> getTopProducts() {
            return topProducts;
        }

        public void setTopProducts(List<TopProductDto> topProducts) {
            this.topProducts = topProducts;
        }
    }

    // 热门产品DTO
    public static class TopProductDto {
        private Long productId;
        private String productName;
        private BigDecimal totalSales;
        private long salesCount;

        // Getters and setters
        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public BigDecimal getTotalSales() {
            return totalSales;
        }

        public void setTotalSales(BigDecimal totalSales) {
            this.totalSales = totalSales;
        }

        public long getSalesCount() {
            return salesCount;
        }

        public void setSalesCount(long salesCount) {
            this.salesCount = salesCount;
        }
    }

    // 用户报表DTO
    public static class UserReportDto {
        private String period;
        private long totalUsers;
        private long newUsers;
        private long activeUsers;
        private double repurchaseRate;
        private BigDecimal averageSpending;
        private List<UserSegmentDto> userSegments;

        // Getters and setters
        public String getPeriod() {
            return period;
        }

        public void setPeriod(String period) {
            this.period = period;
        }

        public long getTotalUsers() {
            return totalUsers;
        }

        public void setTotalUsers(long totalUsers) {
            this.totalUsers = totalUsers;
        }

        public long getNewUsers() {
            return newUsers;
        }

        public void setNewUsers(long newUsers) {
            this.newUsers = newUsers;
        }

        public long getActiveUsers() {
            return activeUsers;
        }

        public void setActiveUsers(long activeUsers) {
            this.activeUsers = activeUsers;
        }

        public double getRepurchaseRate() {
            return repurchaseRate;
        }

        public void setRepurchaseRate(double repurchaseRate) {
            this.repurchaseRate = repurchaseRate;
        }

        public BigDecimal getAverageSpending() {
            return averageSpending;
        }

        public void setAverageSpending(BigDecimal averageSpending) {
            this.averageSpending = averageSpending;
        }

        public List<UserSegmentDto> getUserSegments() {
            return userSegments;
        }

        public void setUserSegments(List<UserSegmentDto> userSegments) {
            this.userSegments = userSegments;
        }
    }

    // 财务报表DTO
    public static class FinancialReportDto {
        private String period;
        private BigDecimal totalRevenue;
        private BigDecimal totalRefunds;
        private BigDecimal netRevenue;
        private BigDecimal operatingExpenses;
        private BigDecimal profit;
        private Map<String, BigDecimal> revenueByChannel;
        private Map<String, BigDecimal> expensesByCategory;

        // Getters and setters
        public String getPeriod() {
            return period;
        }

        public void setPeriod(String period) {
            this.period = period;
        }

        public BigDecimal getTotalRevenue() {
            return totalRevenue;
        }

        public void setTotalRevenue(BigDecimal totalRevenue) {
            this.totalRevenue = totalRevenue;
        }

        public BigDecimal getTotalRefunds() {
            return totalRefunds;
        }

        public void setTotalRefunds(BigDecimal totalRefunds) {
            this.totalRefunds = totalRefunds;
        }

        public BigDecimal getNetRevenue() {
            return netRevenue;
        }

        public void setNetRevenue(BigDecimal netRevenue) {
            this.netRevenue = netRevenue;
        }

        public BigDecimal getOperatingExpenses() {
            return operatingExpenses;
        }

        public void setOperatingExpenses(BigDecimal operatingExpenses) {
            this.operatingExpenses = operatingExpenses;
        }

        public BigDecimal getProfit() {
            return profit;
        }

        public void setProfit(BigDecimal profit) {
            this.profit = profit;
        }

        public Map<String, BigDecimal> getRevenueByChannel() {
            return revenueByChannel;
        }

        public void setRevenueByChannel(Map<String, BigDecimal> revenueByChannel) {
            this.revenueByChannel = revenueByChannel;
        }

        public Map<String, BigDecimal> getExpensesByCategory() {
            return expensesByCategory;
        }

        public void setExpensesByCategory(Map<String, BigDecimal> expensesByCategory) {
            this.expensesByCategory = expensesByCategory;
        }
    }
}