package com.ordersystem.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;

@Configuration
@ConditionalOnProperty(name = "ordersystem.search.elasticsearch.enabled", havingValue = "true")
@EnableElasticsearchRepositories(basePackages = "com.ordersystem.repository.elasticsearch")
public class ElasticSearchConfig {
}
