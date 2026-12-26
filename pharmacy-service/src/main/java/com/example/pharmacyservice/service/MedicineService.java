package com.example.pharmacyservice.service;

import com.example.pharmacyservice.model.entity.Medicine;
import com.example.pharmacyservice.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MedicineService {

    private static final Logger log = LoggerFactory.getLogger(MedicineService.class);

    private final MedicineRepository medicineRepository;

    @Cacheable(value = "medicines", key = "#id")
    public Medicine getMedicineById(Long id) {
        log.info("Cache MISS -> Truy van PostgreSQL cho medicine id={}", id);
        return medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Khong tim thay thuoc id=" + id));
    }

    public Medicine createMedicine(Medicine medicine) {
        return medicineRepository.save(medicine);
    }

    @CacheEvict(value = "medicines", key = "#medicine.id")
    public Medicine updateMedicine(Medicine medicine) {
        Medicine existing = medicineRepository.findById(medicine.getId())
                .orElseThrow(() -> new RuntimeException("Khong tim thay thuoc id=" + medicine.getId()));

        existing.setName(medicine.getName());
        existing.setManufacturer(medicine.getManufacturer());
        existing.setPrice(medicine.getPrice());
        existing.setStockQuantity(medicine.getStockQuantity());

        Medicine saved = medicineRepository.save(existing);
        log.info("Da cap nhat va xoa cache medicines::{}", saved.getId());
        return saved;
    }

    @CacheEvict(value = "medicines", key = "#id")
    public void deleteMedicine(Long id) {
        medicineRepository.deleteById(id);
    }
}
