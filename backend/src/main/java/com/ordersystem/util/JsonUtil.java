package com.ordersystem.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

public class JsonUtil {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static String toJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("JSON序列化失败", e);
        }
    }

    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("JSON反序列化失败", e);
        }
    }

    public static <T> T fromJson(String json, TypeReference<T> typeReference) {
        try {
            return objectMapper.readValue(json, typeReference);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("JSON反序列化失败", e);
        }
    }

    public static List<Map<String, Object>> parseItemsJson(String itemsJson) {
        if (itemsJson == null || itemsJson.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(itemsJson, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException("解析订单项JSON失败", e);
        }
    }

    public static String formatItemsJson(String itemsJson) {
        if (itemsJson == null || itemsJson.isBlank()) {
            return "";
        }
        try {
            List<Map<String, Object>> items = parseItemsJson(itemsJson);
            return items.stream()
                    .map(item -> {
                        Object name = item.get("name");
                        Object quantity = item.get("quantity");
                        Object price = item.get("price");
                        return String.format("%s × %s × %s", 
                                name == null ? "" : name, 
                                quantity == null ? "" : quantity,
                                price == null ? "" : price);
                    })
                    .collect(java.util.stream.Collectors.joining("; "));
        } catch (Exception e) {
            return itemsJson.replaceAll("\r?\n", " ");
        }
    }
}
