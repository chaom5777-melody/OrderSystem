package com.ordersystem.repository.elasticsearch;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import com.ordersystem.model.elasticsearch.ProductIndex;

import java.util.List;

@Repository
@ConditionalOnProperty(name = "ordersystem.search.elasticsearch.enabled", havingValue = "true")
public interface ProductIndexRepository extends ElasticsearchRepository<ProductIndex, Long> {

    List<ProductIndex> findByNameOrDescriptionContaining(String name, String description);

    List<ProductIndex> findByCategory(String category);

    List<ProductIndex> findByPriceBetween(double minPrice, double maxPrice);
}
