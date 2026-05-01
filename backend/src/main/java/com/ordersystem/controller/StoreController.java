package com.ordersystem.controller;

import com.ordersystem.model.Store;
import com.ordersystem.service.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/stores")
public class StoreController {

    @Autowired
    private StoreService storeService;

    @Operation(summary = "获取所有门店", description = "获取所有门店列表")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取门店列表", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Store.class)))
    })
    @GetMapping
    public ResponseEntity<List<Store>> getAllStores() {
        log.info("获取所有门店");
        List<Store> stores = storeService.getAllStores();
        return ResponseEntity.ok(stores);
    }

    @Operation(summary = "根据ID获取门店", description = "根据ID获取门店详情")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取门店详情", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Store.class))),
            @ApiResponse(responseCode = "404", description = "门店不存在")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Store> getStoreById(
            @Parameter(description = "门店ID") @PathVariable Long id) {
        log.info("根据ID获取门店: {}", id);
        return storeService.getStoreById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "创建门店", description = "创建新门店")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功创建门店", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Store.class)))
    })
    @PostMapping
    public ResponseEntity<Store> createStore(
            @Parameter(description = "门店信息") @RequestBody Store store) {
        log.info("创建新门店");
        Store createdStore = storeService.createStore(store);
        return ResponseEntity.ok(createdStore);
    }

    @Operation(summary = "更新门店", description = "更新门店信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功更新门店", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Store.class))),
            @ApiResponse(responseCode = "404", description = "门店不存在")
    })
    @PutMapping("/{id}")
    public ResponseEntity<Store> updateStore(
            @Parameter(description = "门店ID") @PathVariable Long id,
            @Parameter(description = "门店信息") @RequestBody Store store) {
        log.info("更新门店: {}", id);
        try {
            Store updatedStore = storeService.updateStore(id, store);
            return ResponseEntity.ok(updatedStore);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "删除门店", description = "删除门店")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功删除门店"),
            @ApiResponse(responseCode = "404", description = "门店不存在")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStore(
            @Parameter(description = "门店ID") @PathVariable Long id) {
        log.info("删除门店: {}", id);
        try {
            storeService.deleteStore(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
