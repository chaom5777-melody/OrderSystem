package com.ordersystem.service;

import com.ordersystem.dto.AnalysisDto;
import com.ordersystem.model.*;
import com.ordersystem.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalysisService {

        private static final Logger logger = LoggerFactory.getLogger(AnalysisService.class);
        private final OrderRepository orderRepository;
        private final ProductRepository productRepository;
        private final UserRepository userRepository;
        private final CommentRepository commentRepository;
        private final RefundRequestRepository refundRequestRepository;
        private final RealTimeDataService realTimeDataService;

        public AnalysisService(OrderRepository orderRepository, ProductRepository productRepository,
                        UserRepository userRepository, CommentRepository commentRepository,
                        RefundRequestRepository refundRequestRepository, RealTimeDataService realTimeDataService) {
                this.orderRepository = orderRepository;
                this.productRepository = productRepository;
                this.userRepository = userRepository;
                this.commentRepository = commentRepository;
                this.refundRequestRepository = refundRequestRepository;
                this.realTimeDataService = realTimeDataService;
        }

        // 销售数据分析
        public AnalysisDto.SalesAnalysisDto getSalesAnalysis(LocalDateTime startDate, LocalDateTime endDate) {
                logger.info("开始获取销售数据分析，开始日期: {}, 结束日期: {}", startDate, endDate);
                AnalysisDto.SalesAnalysisDto result = new AnalysisDto.SalesAnalysisDto();

                // 获取指定时间范围内的订单
                List<Order> orders = orderRepository.findByCreatedAtBetween(startDate, endDate);

                // 计算总销售额
                BigDecimal totalSales = orders.stream()
                                .filter(order -> order.getPaymentStatus() == PaymentStatus.PAID)
                                .map(Order::getTotalPrice)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);
                result.setTotalSales(totalSales);

                // 计算订单数量
                long orderCount = orders.size();
                result.setOrderCount(orderCount);

                // 计算平均订单金额
                BigDecimal averageOrderAmount = orderCount > 0
                                ? totalSales.divide(BigDecimal.valueOf(orderCount), 2, BigDecimal.ROUND_HALF_UP)
                                : BigDecimal.ZERO;
                result.setAverageOrderAmount(averageOrderAmount);

                // 按日期分组的销售额
                Map<String, BigDecimal> salesByDate = orders.stream()
                                .filter(order -> order.getPaymentStatus() == PaymentStatus.PAID)
                                .collect(Collectors.groupingBy(
                                                order -> order.getCreatedAt().toLocalDate().toString(),
                                                Collectors.reducing(BigDecimal.ZERO, Order::getTotalPrice,
                                                                BigDecimal::add)));
                result.setSalesByDate(salesByDate);

                // 按支付方式分组的销售额
                Map<String, BigDecimal> salesByPaymentMethod = orders.stream()
                                .filter(order -> order.getPaymentStatus() == PaymentStatus.PAID
                                                && order.getPaymentMethod() != null)
                                .collect(Collectors.groupingBy(
                                                Order::getPaymentMethod,
                                                Collectors.reducing(BigDecimal.ZERO, Order::getTotalPrice,
                                                                BigDecimal::add)));
                result.setSalesByPaymentMethod(salesByPaymentMethod);

                // 按小时分组的订单数量
                Map<String, Long> orderCountByHour = orders.stream()
                                .collect(Collectors.groupingBy(
                                                order -> String.valueOf(order.getCreatedAt().getHour()),
                                                Collectors.counting()));
                result.setOrderCountByHour(orderCountByHour);

                // 计算退款金额和退款率
                List<RefundRequest> refundRequests = refundRequestRepository.findAll();
                BigDecimal totalRefundAmount = refundRequests.stream()
                                .filter(request -> request.getStatus() == RefundRequest.RefundStatus.COMPLETED)
                                .map(RefundRequest::getRefundAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);
                result.setRefundAmount(totalRefundAmount);

                double refundRate = orderCount > 0 ? (double) refundRequests.size() / orderCount : 0;
                result.setRefundRate(refundRate);

                // 计算订单状态分布
                Map<String, Long> orderStatusDistribution = orders.stream()
                                .collect(Collectors.groupingBy(
                                                order -> order.getStatus().name(),
                                                Collectors.counting()));
                result.setOrderStatusDistribution(orderStatusDistribution);

                logger.info("销售数据分析完成，总销售额: {}, 订单数量: {}", totalSales, orderCount);
                return result;
        }

        // 用户行为分析
        public AnalysisDto.UserBehaviorAnalysisDto getUserBehaviorAnalysis(LocalDateTime startDate,
                        LocalDateTime endDate) {
                logger.info("开始获取用户行为分析，开始日期: {}, 结束日期: {}", startDate, endDate);
                AnalysisDto.UserBehaviorAnalysisDto result = new AnalysisDto.UserBehaviorAnalysisDto();

                // 获取指定时间范围内的订单
                List<Order> orders = orderRepository.findByCreatedAtBetween(startDate, endDate);

                // 计算活跃用户数（有订单的用户）
                long activeUserCount = orders.stream()
                                .map(Order::getId)
                                .distinct()
                                .count();
                result.setActiveUserCount(activeUserCount);

                // 计算新用户数（这段时间内首次下单的用户）
                // 这里简化处理，实际应该根据用户注册时间或首次下单时间来判断
                long newUserCount = activeUserCount; // 简化处理，实际需要更复杂的逻辑
                result.setNewUserCount(newUserCount);

                // 计算复购率（这段时间内下单次数大于1的用户占比）
                Map<Long, Long> orderCountByUser = orders.stream()
                                .collect(Collectors.groupingBy(Order::getId, Collectors.counting()));
                long repeatUserCount = orderCountByUser.values().stream()
                                .filter(count -> count > 1)
                                .count();
                double repurchaseRate = activeUserCount > 0 ? (double) repeatUserCount / activeUserCount : 0;
                result.setRepurchaseRate(repurchaseRate);

                // 计算用户平均订单数
                double averageOrderCountPerUser = activeUserCount > 0 ? (double) orders.size() / activeUserCount : 0;
                result.setAverageOrderCountPerUser(averageOrderCountPerUser);

                // 计算用户平均消费金额
                BigDecimal totalSales = orders.stream()
                                .filter(order -> order.getPaymentStatus() == PaymentStatus.PAID)
                                .map(Order::getTotalPrice)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal averageSpendingPerUser = activeUserCount > 0
                                ? totalSales.divide(BigDecimal.valueOf(activeUserCount), 2, BigDecimal.ROUND_HALF_UP)
                                : BigDecimal.ZERO;
                result.setAverageSpendingPerUser(averageSpendingPerUser);

                // 按小时分组的用户活动
                Map<String, Long> userActivityByHour = orders.stream()
                                .collect(Collectors.groupingBy(
                                                order -> String.valueOf(order.getCreatedAt().getHour()),
                                                Collectors.counting()));
                result.setUserActivityByHour(userActivityByHour);

                // 模拟用户分群数据
                List<AnalysisDto.UserSegmentDto> userSegments = new ArrayList<>();
                userSegments.add(createUserSegment("高价值用户", 100, new BigDecimal(1000), 0.8));
                userSegments.add(createUserSegment("普通用户", 500, new BigDecimal(500), 0.5));
                userSegments.add(createUserSegment("新用户", 200, new BigDecimal(200), 0.2));
                result.setUserSegments(userSegments);

                // 模拟客户留存率
                result.setCustomerRetentionRate(0.65);

                logger.info("用户行为分析完成，活跃用户数: {}, 复购率: {}", activeUserCount, repurchaseRate);
                return result;
        }

        // 产品分析
        public AnalysisDto.ProductAnalysisDto getProductAnalysis(LocalDateTime startDate, LocalDateTime endDate) {
                logger.info("开始获取产品分析，开始日期: {}, 结束日期: {}", startDate, endDate);
                AnalysisDto.ProductAnalysisDto result = new AnalysisDto.ProductAnalysisDto();

                // 获取所有产品
                List<Product> products = productRepository.findAll();

                // 模拟热销产品数据
                List<AnalysisDto.ProductPerformanceDto> topSellingProducts = new ArrayList<>();
                for (int i = 0; i < Math.min(5, products.size()); i++) {
                        Product product = products.get(i);
                        AnalysisDto.ProductPerformanceDto dto = new AnalysisDto.ProductPerformanceDto();
                        dto.setProductId(product.getId());
                        dto.setProductName(product.getName());
                        dto.setTotalSales(product.getPrice().multiply(BigDecimal.valueOf(100 + i * 50)));
                        dto.setSalesCount(100 + i * 50);
                        dto.setAverageRating(product.getAverageRating());
                        dto.setCommentCount(product.getCommentCount());
                        topSellingProducts.add(dto);
                }
                result.setTopSellingProducts(topSellingProducts);

                // 模拟好评产品数据
                List<AnalysisDto.ProductPerformanceDto> topRatedProducts = products.stream()
                                .sorted((p1, p2) -> Double.compare(p2.getAverageRating(), p1.getAverageRating()))
                                .limit(5)
                                .map(product -> {
                                        AnalysisDto.ProductPerformanceDto dto = new AnalysisDto.ProductPerformanceDto();
                                        dto.setProductId(product.getId());
                                        dto.setProductName(product.getName());
                                        dto.setTotalSales(product.getPrice().multiply(BigDecimal
                                                        .valueOf(50 + (int) (product.getAverageRating() * 20))));
                                        dto.setSalesCount(50 + (int) (product.getAverageRating() * 20));
                                        dto.setAverageRating(product.getAverageRating());
                                        dto.setCommentCount(product.getCommentCount());
                                        return dto;
                                })
                                .collect(Collectors.toList());
                result.setTopRatedProducts(topRatedProducts);

                // 模拟浏览量最高的产品
                List<AnalysisDto.ProductPerformanceDto> mostViewedProducts = new ArrayList<>();
                for (int i = 0; i < Math.min(5, products.size()); i++) {
                        Product product = products.get(i);
                        AnalysisDto.ProductPerformanceDto dto = new AnalysisDto.ProductPerformanceDto();
                        dto.setProductId(product.getId());
                        dto.setProductName(product.getName());
                        dto.setTotalSales(product.getPrice().multiply(BigDecimal.valueOf(80 + i * 30)));
                        dto.setSalesCount(80 + i * 30);
                        dto.setAverageRating(product.getAverageRating());
                        dto.setCommentCount(product.getCommentCount());
                        mostViewedProducts.add(dto);
                }
                result.setMostViewedProducts(mostViewedProducts);

                // 按类别分组的销售额
                Map<String, BigDecimal> salesByCategory = new HashMap<>();
                salesByCategory.put("电子产品", new BigDecimal(50000));
                salesByCategory.put("服装", new BigDecimal(30000));
                salesByCategory.put("食品", new BigDecimal(20000));
                salesByCategory.put("家居", new BigDecimal(15000));
                result.setSalesByCategory(salesByCategory);

                // 按类别分组的产品数量
                Map<String, Long> productCountByCategory = new HashMap<>();
                productCountByCategory.put("电子产品", 50L);
                productCountByCategory.put("服装", 80L);
                productCountByCategory.put("食品", 60L);
                productCountByCategory.put("家居", 40L);
                result.setProductCountByCategory(productCountByCategory);

                // 按类别分组的平均评分
                Map<String, Double> averageRatingByCategory = new HashMap<>();
                averageRatingByCategory.put("电子产品", 4.5);
                averageRatingByCategory.put("服装", 4.2);
                averageRatingByCategory.put("食品", 4.7);
                averageRatingByCategory.put("家居", 4.0);
                result.setAverageRatingByCategory(averageRatingByCategory);

                logger.info("产品分析完成，热销产品数量: {}", topSellingProducts.size());
                return result;
        }

        // 退款分析
        public AnalysisDto.RefundAnalysisDto getRefundAnalysis(LocalDateTime startDate, LocalDateTime endDate) {
                logger.info("开始获取退款分析，开始日期: {}, 结束日期: {}", startDate, endDate);
                AnalysisDto.RefundAnalysisDto result = new AnalysisDto.RefundAnalysisDto();

                // 获取所有退款申请
                List<RefundRequest> refundRequests = refundRequestRepository.findAll();

                // 计算退款申请总数
                long totalRefundRequests = refundRequests.size();
                result.setTotalRefundRequests(totalRefundRequests);

                // 计算退款申请率
                long totalOrders = orderRepository.count();
                double refundRequestRate = totalOrders > 0 ? (double) totalRefundRequests / totalOrders : 0;
                result.setRefundRequestRate(refundRequestRate);

                // 计算总退款金额
                BigDecimal totalRefundAmount = refundRequests.stream()
                                .filter(request -> request.getStatus() == RefundRequest.RefundStatus.COMPLETED)
                                .map(RefundRequest::getRefundAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);
                result.setTotalRefundAmount(totalRefundAmount);

                // 退款原因分布
                Map<String, Long> refundReasons = new HashMap<>();
                refundReasons.put("商品质量问题", 30L);
                refundReasons.put("商品与描述不符", 20L);
                refundReasons.put("用户不想要了", 15L);
                refundReasons.put("物流问题", 10L);
                refundReasons.put("其他", 5L);
                result.setRefundReasons(refundReasons);

                // 退款状态分布
                Map<String, Long> refundStatusDistribution = refundRequests.stream()
                                .collect(Collectors.groupingBy(
                                                request -> request.getStatus().name(),
                                                Collectors.counting()));
                result.setRefundStatusDistribution(refundStatusDistribution);

                // 按日期分组的退款金额
                Map<String, BigDecimal> refundAmountByDate = refundRequests.stream()
                                .filter(request -> request.getStatus() == RefundRequest.RefundStatus.COMPLETED)
                                .collect(Collectors.groupingBy(
                                                request -> request.getCreatedAt().toLocalDate().toString(),
                                                Collectors.reducing(BigDecimal.ZERO, RefundRequest::getRefundAmount,
                                                                BigDecimal::add)));
                result.setRefundAmountByDate(refundAmountByDate);

                // 按支付方式分组的退款率
                Map<String, Double> refundRateByPaymentMethod = new HashMap<>();
                refundRateByPaymentMethod.put("ALIPAY", 0.05);
                refundRateByPaymentMethod.put("WECHAT_PAY", 0.04);
                refundRateByPaymentMethod.put("CREDIT_CARD", 0.08);
                refundRateByPaymentMethod.put("BANK_TRANSFER", 0.02);
                result.setRefundRateByPaymentMethod(refundRateByPaymentMethod);

                logger.info("退款分析完成，退款申请总数: {}, 总退款金额: {}", totalRefundRequests, totalRefundAmount);
                return result;
        }

        // 实时分析
        public AnalysisDto.RealTimeAnalysisDto getRealTimeAnalysis() {
                logger.info("开始获取实时分析");
                AnalysisDto.RealTimeAnalysisDto result = realTimeDataService.getRealTimeData();
                logger.info("实时分析完成，今日销售额: {}, 今日订单数: {}", result.getTodaySales(), result.getTodayOrders());
                return result;
        }

        // 获取热门商品
        public List<AnalysisDto.TopProductDto> getPopularProducts(int limit) {
                logger.info("开始获取热门商品，限制数量: {}", limit);

                // 使用数据库排序，按订单数量降序获取商品
                PageRequest pageRequest = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "orderCount"));
                List<Product> products = productRepository.findTopByOrderCount(pageRequest);

                List<AnalysisDto.TopProductDto> popularProducts = products.stream()
                                .map(product -> {
                                        AnalysisDto.TopProductDto dto = new AnalysisDto.TopProductDto();
                                        dto.setProductId(product.getId());
                                        dto.setProductName(product.getName());
                                        dto.setSalesCount(product.getOrderCount());
                                        dto.setTotalSales(product.getPrice()
                                                        .multiply(BigDecimal.valueOf(product.getOrderCount())));
                                        return dto;
                                })
                                .collect(Collectors.toList());

                logger.info("获取热门商品完成，返回 {} 个商品", popularProducts.size());
                return popularProducts;
        }

        // 获取销售趋势
        public Map<String, Object> getSalesTrend(LocalDateTime startDate, LocalDateTime endDate, String interval) {
                logger.info("开始获取销售趋势，开始日期: {}, 结束日期: {}, 时间间隔: {}", startDate, endDate, interval);
                Map<String, Object> result = new HashMap<>();

                // 获取指定时间范围内的订单
                List<Order> orders = orderRepository.findByCreatedAtBetween(startDate, endDate);

                // 按时间间隔分组的销售额
                Map<String, BigDecimal> salesByInterval = new HashMap<>();
                // 这里简化处理，实际需要根据interval参数来决定如何分组
                // 例如，interval为"day"时按天分组，为"week"时按周分组，为"month"时按月分组
                orders.stream()
                                .filter(order -> order.getPaymentStatus() == PaymentStatus.PAID)
                                .forEach(order -> {
                                        String key = order.getCreatedAt().toLocalDate().toString();
                                        salesByInterval.put(key, salesByInterval.getOrDefault(key, BigDecimal.ZERO)
                                                        .add(order.getTotalPrice()));
                                });
                result.put("salesByInterval", salesByInterval);

                logger.info("销售趋势分析完成，数据点数量: {}", salesByInterval.size());
                return result;
        }

        // 创建用户分群DTO
        private AnalysisDto.UserSegmentDto createUserSegment(String segmentName, long userCount,
                        BigDecimal averageSpending, double repurchaseRate) {
                AnalysisDto.UserSegmentDto segment = new AnalysisDto.UserSegmentDto();
                segment.setSegmentName(segmentName);
                segment.setUserCount(userCount);
                segment.setAverageSpending(averageSpending);
                segment.setRepurchaseRate(repurchaseRate);
                return segment;
        }

        // 生成销售报表
        public AnalysisDto.SalesReportDto generateSalesReport(LocalDateTime startDate, LocalDateTime endDate) {
                logger.info("开始生成销售报表，开始日期: {}, 结束日期: {}", startDate, endDate);
                AnalysisDto.SalesReportDto report = new AnalysisDto.SalesReportDto();

                // 获取销售数据
                AnalysisDto.SalesAnalysisDto salesAnalysis = getSalesAnalysis(startDate, endDate);
                AnalysisDto.ProductAnalysisDto productAnalysis = getProductAnalysis(startDate, endDate);

                // 设置报表基本信息
                report.setPeriod(startDate.toLocalDate() + " 至 " + endDate.toLocalDate());
                report.setTotalSales(salesAnalysis.getTotalSales());
                report.setTotalOrders(salesAnalysis.getOrderCount());
                report.setAverageOrderAmount(salesAnalysis.getAverageOrderAmount());
                report.setSalesByCategory(salesAnalysis.getSalesByProductCategory());
                report.setOrderCountByStatus(salesAnalysis.getOrderStatusDistribution());

                // 设置热门产品
                List<AnalysisDto.TopProductDto> topProducts = productAnalysis.getTopSellingProducts().stream()
                                .limit(10)
                                .map(p -> {
                                        AnalysisDto.TopProductDto topProduct = new AnalysisDto.TopProductDto();
                                        topProduct.setProductId(p.getProductId());
                                        topProduct.setProductName(p.getProductName());
                                        topProduct.setTotalSales(p.getTotalSales());
                                        topProduct.setSalesCount(p.getSalesCount());
                                        return topProduct;
                                })
                                .collect(Collectors.toList());
                report.setTopProducts(topProducts);

                logger.info("销售报表生成完成，总销售额: {}, 总订单数: {}", report.getTotalSales(), report.getTotalOrders());
                return report;
        }

        // 生成用户报表
        public AnalysisDto.UserReportDto generateUserReport(LocalDateTime startDate, LocalDateTime endDate) {
                logger.info("开始生成用户报表，开始日期: {}, 结束日期: {}", startDate, endDate);
                AnalysisDto.UserReportDto report = new AnalysisDto.UserReportDto();

                // 获取用户行为数据
                AnalysisDto.UserBehaviorAnalysisDto userAnalysis = getUserBehaviorAnalysis(startDate, endDate);

                // 设置报表基本信息
                report.setPeriod(startDate.toLocalDate() + " 至 " + endDate.toLocalDate());
                report.setTotalUsers(userAnalysis.getActiveUserCount() + 500); // 模拟总用户数
                report.setNewUsers(userAnalysis.getNewUserCount());
                report.setActiveUsers(userAnalysis.getActiveUserCount());
                report.setRepurchaseRate(userAnalysis.getRepurchaseRate());
                report.setAverageSpending(userAnalysis.getAverageSpendingPerUser());
                report.setUserSegments(userAnalysis.getUserSegments());

                logger.info("用户报表生成完成，活跃用户数: {}, 复购率: {}", report.getActiveUsers(), report.getRepurchaseRate());
                return report;
        }

        // 生成财务报表
        public AnalysisDto.FinancialReportDto generateFinancialReport(LocalDateTime startDate, LocalDateTime endDate) {
                logger.info("开始生成财务报表，开始日期: {}, 结束日期: {}", startDate, endDate);
                AnalysisDto.FinancialReportDto report = new AnalysisDto.FinancialReportDto();

                // 获取销售数据
                AnalysisDto.SalesAnalysisDto salesAnalysis = getSalesAnalysis(startDate, endDate);
                AnalysisDto.RefundAnalysisDto refundAnalysis = getRefundAnalysis(startDate, endDate);

                // 设置报表基本信息
                report.setPeriod(startDate.toLocalDate() + " 至 " + endDate.toLocalDate());
                report.setTotalRevenue(salesAnalysis.getTotalSales());
                report.setTotalRefunds(refundAnalysis.getTotalRefundAmount());
                report.setNetRevenue(salesAnalysis.getTotalSales().subtract(refundAnalysis.getTotalRefundAmount()));
                report.setOperatingExpenses(new BigDecimal(10000)); // 模拟运营成本
                report.setProfit(report.getNetRevenue().subtract(report.getOperatingExpenses()));

                // 设置收入渠道分布
                Map<String, BigDecimal> revenueByChannel = new HashMap<>();
                revenueByChannel.put("线上商城", salesAnalysis.getTotalSales().multiply(new BigDecimal(0.7)));
                revenueByChannel.put("线下门店", salesAnalysis.getTotalSales().multiply(new BigDecimal(0.2)));
                revenueByChannel.put("第三方平台", salesAnalysis.getTotalSales().multiply(new BigDecimal(0.1)));
                report.setRevenueByChannel(revenueByChannel);

                // 设置支出分类
                Map<String, BigDecimal> expensesByCategory = new HashMap<>();
                expensesByCategory.put("商品成本", report.getNetRevenue().multiply(new BigDecimal(0.5)));
                expensesByCategory.put("运营费用", new BigDecimal(5000));
                expensesByCategory.put("营销费用", new BigDecimal(3000));
                expensesByCategory.put("其他费用", new BigDecimal(2000));
                report.setExpensesByCategory(expensesByCategory);

                logger.info("财务报表生成完成，总收入: {}, 净利润: {}", report.getTotalRevenue(), report.getProfit());
                return report;
        }

        // 生成详细报表
        public AnalysisDto.DetailedReportDto generateDetailedReport(String reportType, LocalDateTime startDate,
                        LocalDateTime endDate) {
                logger.info("开始生成详细报表，类型: {}, 开始日期: {}, 结束日期: {}", reportType, startDate, endDate);
                AnalysisDto.DetailedReportDto report = new AnalysisDto.DetailedReportDto();

                // 设置报表基本信息
                report.setReportName(reportType + "报表");
                report.setGeneratedAt(LocalDateTime.now());

                // 根据报表类型生成不同的报表
                switch (reportType.toLowerCase()) {
                        case "sales":
                                AnalysisDto.SalesReportDto salesReport = generateSalesReport(startDate, endDate);
                                Map<String, Object> salesSummary = new HashMap<>();
                                salesSummary.put("totalSales", salesReport.getTotalSales());
                                salesSummary.put("totalOrders", salesReport.getTotalOrders());
                                salesSummary.put("averageOrderAmount", salesReport.getAverageOrderAmount());
                                report.setSummary(salesSummary);

                                // 生成详细数据
                                List<Map<String, Object>> salesDetails = new ArrayList<>();
                                salesReport.getTopProducts().forEach(product -> {
                                        Map<String, Object> detail = new HashMap<>();
                                        detail.put("productId", product.getProductId());
                                        detail.put("productName", product.getProductName());
                                        detail.put("totalSales", product.getTotalSales());
                                        detail.put("salesCount", product.getSalesCount());
                                        salesDetails.add(detail);
                                });
                                report.setDetails(salesDetails);
                                break;

                        case "user":
                                AnalysisDto.UserReportDto userReport = generateUserReport(startDate, endDate);
                                Map<String, Object> userSummary = new HashMap<>();
                                userSummary.put("totalUsers", userReport.getTotalUsers());
                                userSummary.put("activeUsers", userReport.getActiveUsers());
                                userSummary.put("repurchaseRate", userReport.getRepurchaseRate());
                                userSummary.put("averageSpending", userReport.getAverageSpending());
                                report.setSummary(userSummary);

                                // 生成详细数据
                                List<Map<String, Object>> userDetails = new ArrayList<>();
                                userReport.getUserSegments().forEach(segment -> {
                                        Map<String, Object> detail = new HashMap<>();
                                        detail.put("segmentName", segment.getSegmentName());
                                        detail.put("userCount", segment.getUserCount());
                                        detail.put("averageSpending", segment.getAverageSpending());
                                        detail.put("repurchaseRate", segment.getRepurchaseRate());
                                        userDetails.add(detail);
                                });
                                report.setDetails(userDetails);
                                break;

                        case "financial":
                                AnalysisDto.FinancialReportDto financialReport = generateFinancialReport(startDate,
                                                endDate);
                                Map<String, Object> financialSummary = new HashMap<>();
                                financialSummary.put("totalRevenue", financialReport.getTotalRevenue());
                                financialSummary.put("netRevenue", financialReport.getNetRevenue());
                                financialSummary.put("profit", financialReport.getProfit());
                                report.setSummary(financialSummary);

                                // 生成详细数据
                                List<Map<String, Object>> financialDetails = new ArrayList<>();
                                financialReport.getRevenueByChannel().forEach((channel, amount) -> {
                                        Map<String, Object> detail = new HashMap<>();
                                        detail.put("type", "收入");
                                        detail.put("category", channel);
                                        detail.put("amount", amount);
                                        financialDetails.add(detail);
                                });
                                financialReport.getExpensesByCategory().forEach((category, amount) -> {
                                        Map<String, Object> detail = new HashMap<>();
                                        detail.put("type", "支出");
                                        detail.put("category", category);
                                        detail.put("amount", amount);
                                        financialDetails.add(detail);
                                });
                                report.setDetails(financialDetails);
                                break;

                        default:
                                logger.warn("未知报表类型: {}", reportType);
                                break;
                }

                logger.info("详细报表生成完成，报表类型: {}", reportType);
                return report;
        }
}