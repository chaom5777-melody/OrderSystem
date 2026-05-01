package com.ordersystem.service;

import com.ordersystem.model.Store;
import com.ordersystem.repository.StoreRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class StoreService {

    @Autowired
    private StoreRepository storeRepository;

    public List<Store> getAllStores() {
        log.info("获取所有门店");
        return storeRepository.findAll();
    }

    public Optional<Store> getStoreById(Long id) {
        log.info("根据ID获取门店: {}", id);
        return storeRepository.findById(id);
    }

    public Store createStore(Store store) {
        log.info("创建新门店: {}", store.getName());
        return storeRepository.save(store);
    }

    public Store updateStore(Long id, Store store) {
        log.info("更新门店: {}", id);
        Store existingStore = storeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("门店不存在"));

        existingStore.setName(store.getName());
        existingStore.setAddress(store.getAddress());
        existingStore.setPhone(store.getPhone());
        existingStore.setStatus(store.isStatus());
        existingStore.setDescription(store.getDescription());
        existingStore.setOpeningHours(store.getOpeningHours());

        return storeRepository.save(existingStore);
    }

    public void deleteStore(Long id) {
        log.info("删除门店: {}", id);
        storeRepository.deleteById(id);
    }
}
