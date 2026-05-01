package com.ordersystem.controller;

import com.ordersystem.dto.AnalysisDto;
import com.ordersystem.service.AnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@RestController
@RequestMapping("/api/analysis")
@Tag(name = "数据分析", description = "销售数据和用户行为分析API")
public class AnalysisController {

        private static final Logger logger = LoggerFactory.getLogger(AnalysisController.class);
        private final AnalysisService analysisService;

        public AnalysisController(AnalysisService analysisService) {
                this.analysisService = analysisService;
        }

        @GetMapping("/sales")
        @Operation(summary = "获取销售数据分析", description = "获取指定时间范围内的销售数据分析")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "成功获取销售数据分析")
        })
        public ResponseEntity<AnalysisDto.SalesAnalysisDto> getSalesAnalysis(
                        @Parameter(description = "开始日期，格式：yyyy-MM-dd HH:mm:ss") @RequestParam String startDate,
                        @Parameter(description = "结束日期，格式：yyyy-MM-dd HH:mm:ss") @RequestParam String endDate) {
                logger.info("开始获取销售数据分析，开始日期: {}, 结束日期: {}", startDate, endDate);
                LocalDateTime start = LocalDateTime.parse(startDate,
                                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                LocalDateTime end = LocalDateTime.parse(endDate, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                AnalysisDto.SalesAnalysisDto result = analysisService.getSalesAnalysis(start, end);
                logger.info("获取销售数据分析成功");
                return ResponseEntity.ok(result);
        }

        @GetMapping("/user-behavior")
        @Operation(summary = "获取用户行为分析", description = "获取指定时间范围内的用户行为分析")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "成功获取用户行为分析")
        })
        public ResponseEntity<AnalysisDto.UserBehaviorAnalysisDto> getUserBehaviorAnalysis(
                        @Parameter(description = "开始日期，格式：yyyy-MM-dd HH:mm:ss") @RequestParam String startDate,
                        @Parameter(description = "结束日期，格式：yyyy-MM-dd HH:mm:ss") @RequestParam String endDate) {
                logger.info("开始获取用户行为分析，开始日期: {}, 结束日期: {}", startDate, endDate);
                LocalDateTime start = LocalDateTime.parse(startDate,
                                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                LocalDateTime end = LocalDateTime.parse(endDate, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                AnalysisDto.UserBehaviorAnalysisDto result = analysisService.getUserBehaviorAnalysis(start, end);
                logger.info("获取用户行为分析成功");
                return ResponseEntity.ok(result);
        }

        @GetMapping("/products")
        @Operation(summary = "获取产品分析", description = "获取指定时间范围内的产品分析")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "成功获取产品分析")
        })
        public ResponseEntity<AnalysisDto.ProductAnalysisDto> getProductAnalysis(
                        @Parameter(description = "开始日期，格式：yyyy-MM-dd HH:mm:ss") @RequestParam String startDate,
                        @Parameter(description = "结束日期，格式：yyyy-MM-dd HH:mm:ss") @RequestParam String endDate) {
                logger.info("开始获取产品分析，开始日期: {}, 结束日期: {}", startDate, endDate);
                LocalDateTime start = LocalDateTime.parse(startDate,
                                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                LocalDateTime end = LocalDateTime.parse(endDate, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                AnalysisDto.ProductAnalysisDto result = analysisService.getProductAnalysis(start, end);
                logger.info("获取产品分析成功");
                return ResponseEntity.ok(result);
        }

        @GetMapping("/refunds")
        @Operation(summary = "获取退款分析", description = "获取指定时间范围内的退款分析")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "成功获取退款分析")
        })
        public ResponseEntity<AnalysisDto.RefundAnalysisDto> getRefundAnalysis(
                        @Parameter(description = "开始日期，格式：yyyy-MM-dd HH:mm:ss") @RequestParam String startDate,
                        @Parameter(description = "结束日期，格式：yyyy-MM-dd HH:mm:ss") @RequestParam String endDate) {
                logger.info("开始获取退款分析，开始日期: {}, 结束日期: {}", startDate, endDate);
                LocalDateTime start = LocalDateTime.parse(startDate,
                                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                LocalDateTime end = LocalDateTime.parse(endDate, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                AnalysisDto.RefundAnalysisDto result = analysisService.getRefundAnalysis(start, end);
                logger.info("获取退款分析成功");
                return ResponseEntity.ok(result);
        }

        @GetMapping("/real-time")
        @Operation(summary = "获取实时分析", description = "获取实时数据分析")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "成功获取实时分析")
        })
        public ResponseEntity<AnalysisDto.RealTimeAnalysisDto> getRealTimeAnalysis() {
                logger.info("开始获取实时分析");
                AnalysisDto.RealTimeAnalysisDto result = analysisService.getRealTimeAnalysis();
                logger.info("获取实时分析成功");
                return ResponseEntity.ok(result);
        }

        @GetMapping("/popular-products")
        @Operation(summary = "获取热门商品", description = "获取热门商品列表")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "成功获取热门商品")
        })
        public ResponseEntity<java.util.List<AnalysisDto.TopProductDto>> getPopularProducts(
                        @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") int limit) {
                logger.info("开始获取热门商品，限制数量: {}", limit);
                java.util.List<AnalysisDto.TopProductDto> result = analysisService.getPopularProducts(limit);
                logger.info("获取热门商品成功");
                return ResponseEntity.ok(result);
        }

        @GetMapping("/sales-trend")
        @Operation(summary = "获取销售趋势", description = "获取指定时间范围内的销售趋势")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "成功获取销售趋势")
        })
        public ResponseEntity<Map<String, Object>> getSalesTrend(
                        @Parameter(description = "开始日期，格式：yyyy-MM-dd HH:mm:ss") @RequestParam String startDate,
                        @Parameter(description = "结束日期，格式：yyyy-MM-dd HH:mm:ss") @RequestParam String endDate,
                        @Parameter(description = "时间间隔，可选值：day, week, month") @RequestParam(defaultValue = "day") String interval) {
                logger.info("开始获取销售趋势，开始日期: {}, 结束日期: {}, 时间间隔: {}", startDate, endDate, interval);
                LocalDateTime start = LocalDateTime.parse(startDate,
                                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                LocalDateTime end = LocalDateTime.parse(endDate, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                Map<String, Object> result = analysisService.getSalesTrend(start, end, interval);
                logger.info("获取销售趋势成功");
                return ResponseEntity.ok(result);
        }

        @GetMapping("/reports/sales")
        @Operation(summary = "生成销售报表", description = "生成指定时间范围内的销售报表")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "成功生成销售报表")
        })
        public ResponseEntity<AnalysisDto.SalesReportDto> generateSalesReport(
                        @Parameter(description = "开始日期，格式：yyyy-MM-dd HH:mm:ss") @RequestParam String startDate,
                        @Parameter(description = "结束日期，格式：yyyy-MM-dd HH:mm:ss") @RequestParam String endDate) {
                logger.info("开始生成销售报表，开始日期: {}, 结束日期: {}", startDate, endDate);
                LocalDateTime start = LocalDateTime.parse(startDate,
                                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                LocalDateTime end = LocalDateTime.parse(endDate, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                AnalysisDto.SalesReportDto result = analysisService.generateSalesReport(start, end);
                logger.info("生成销售报表成功");
                return ResponseEntity.ok(result);
        }

        @GetMapping("/reports/user")
        @Operation(summary = "生成用户报表", description = "生成指定时间范围内的用户报表")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "成功生成用户报表")
        })
        public ResponseEntity<AnalysisDto.UserReportDto> generateUserReport(
                        @Parameter(description = "开始日期，格式：yyyy-MM-dd HH:mm:ss") @RequestParam String startDate,
                        @Parameter(description = "结束日期，格式：yyyy-MM-dd HH:mm:ss") @RequestParam String endDate) {
                logger.info("开始生成用户报表，开始日期: {}, 结束日期: {}", startDate, endDate);
                LocalDateTime start = LocalDateTime.parse(startDate,
                                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                LocalDateTime end = LocalDateTime.parse(endDate, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                AnalysisDto.UserReportDto result = analysisService.generateUserReport(start, end);
                logger.info("生成用户报表成功");
                return ResponseEntity.ok(result);
        }

        @GetMapping("/reports/financial")
        @Operation(summary = "生成财务报表", description = "生成指定时间范围内的财务报表")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "成功生成财务报表")
        })
        public ResponseEntity<AnalysisDto.FinancialReportDto> generateFinancialReport(
                        @Parameter(description = "开始日期，格式：yyyy-MM-dd HH:mm:ss") @RequestParam String startDate,
                        @Parameter(description = "结束日期，格式：yyyy-MM-dd HH:mm:ss") @RequestParam String endDate) {
                logger.info("开始生成财务报表，开始日期: {}, 结束日期: {}", startDate, endDate);
                LocalDateTime start = LocalDateTime.parse(startDate,
                                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                LocalDateTime end = LocalDateTime.parse(endDate, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                AnalysisDto.FinancialReportDto result = analysisService.generateFinancialReport(start, end);
                logger.info("生成财务报表成功");
                return ResponseEntity.ok(result);
        }

        @GetMapping("/reports/detailed")
        @Operation(summary = "生成详细报表", description = "生成指定类型的详细报表")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "成功生成详细报表")
        })
        public ResponseEntity<AnalysisDto.DetailedReportDto> generateDetailedReport(
                        @Parameter(description = "报表类型，可选值：sales, user, financial") @RequestParam String reportType,
                        @Parameter(description = "开始日期，格式：yyyy-MM-dd HH:mm:ss") @RequestParam String startDate,
                        @Parameter(description = "结束日期，格式：yyyy-MM-dd HH:mm:ss") @RequestParam String endDate) {
                logger.info("开始生成详细报表，类型: {}, 开始日期: {}, 结束日期: {}", reportType, startDate, endDate);
                LocalDateTime start = LocalDateTime.parse(startDate,
                                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                LocalDateTime end = LocalDateTime.parse(endDate, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                AnalysisDto.DetailedReportDto result = analysisService.generateDetailedReport(reportType, start, end);
                logger.info("生成详细报表成功");
                return ResponseEntity.ok(result);
        }
}