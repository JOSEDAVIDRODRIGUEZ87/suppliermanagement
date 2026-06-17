package com.jdr.suppliermanagement_backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.jdr.suppliermanagement_backend.repositories.SupplierRepository;
import com.jdr.suppliermanagement_backend.models.Suppliers;
import com.jdr.suppliermanagement_backend.dto.UpdateSupplierDTO;

import java.util.List;
import java.util.Map;

@Service
public class SupplierService {

    @Autowired
    private SupplierRepository supplierRepository;

    public List<Suppliers> findAll() {
        return supplierRepository.findAllByOrderByRegistrationDateDesc();
    }

    @Transactional
    public Suppliers registerSupplier(Suppliers supplier) {
        // Validación de negocio centralizada
        if (supplierRepository.existsByNitCompany(supplier.getNitCompany())) {
            throw new RuntimeException("El NIT ya existe en el sistema.");
        }
        
        // Regla de negocio: Valor por defecto
        if (supplier.getRegistrationStatus() == null) {
            supplier.setRegistrationStatus("ACTIVE");
        }
        
        supplier.setLoadType("MANUAL"); // Marcamos explícitamente que viene de interfaz
        
        return supplierRepository.save(supplier);
    }

    @Transactional
    public Suppliers update(Long id, UpdateSupplierDTO details) {
        Suppliers supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado con ID: " + id));

        // Actualización selectiva
        supplier.setNameCompany(details.getNameCompany());
        supplier.setRegistrationStatus(details.getRegistrationStatus());

        return supplierRepository.save(supplier);
    }
    
    @Transactional
    public void saveAll(List<Suppliers> suppliers) {
        // El robot usará esto para inserción masiva
        supplierRepository.saveAll(suppliers);
    }

    @Transactional
    public Map<String, Integer> processBulkInsert(List<Suppliers> suppliersList) {
        int inserted = 0;
        int skipped = 0;
        List<Suppliers> validSuppliers = new java.util.ArrayList<>();

        for (Suppliers s : suppliersList) {
            // 1. Validación básica: evitar nulos
            if (s.getNitCompany() == null) {
                skipped++;
                continue;
            }

            // 2. Validación de duplicidad: Verificar si ya existe en la BD
            if (supplierRepository.existsByNitCompany(s.getNitCompany())) {
                skipped++;
            } else {
                // 3. Aplicar reglas de negocio para carga automática
                s.setLoadType("AUTOMATIC");
                s.setRegistrationStatus("ACTIVE");
                validSuppliers.add(s);
                inserted++;
            }
        }

        // 4. Inserción masiva si hay datos válidos
        if (!validSuppliers.isEmpty()) {
            supplierRepository.saveAll(validSuppliers);
        }

        return Map.of("inserted", inserted, "skipped", skipped);
    }
}