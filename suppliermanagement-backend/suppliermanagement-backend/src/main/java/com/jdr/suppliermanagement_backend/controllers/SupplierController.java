package com.jdr.suppliermanagement_backend.controllers;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.Valid;

import com.jdr.suppliermanagement_backend.models.Suppliers;
import com.jdr.suppliermanagement_backend.models.UploadFiles;
import com.jdr.suppliermanagement_backend.dto.UpdateSupplierDTO;
import com.jdr.suppliermanagement_backend.services.SupplierService; // ✅ Inyectado
import com.jdr.suppliermanagement_backend.services.UploadFileService; // ✅ Inyectado

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/suppliers")
@Tag(name = "Supplier Controller", description = "Endpoints for manual management, supplier queries, and file uploads")
public class SupplierController {

    @Autowired
    private SupplierService supplierService;

    @Autowired
    private UploadFileService uploadFileService;

    @Operation(summary = "Register a supplier manually")
    @PostMapping("/manual")
    public ResponseEntity<?> registerSupplierManually(@Valid @RequestBody Suppliers supplier) {
        try {
            Suppliers saved = supplierService.registerSupplier(supplier);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    @Operation(summary = "Get all suppliers")
    @GetMapping
    public ResponseEntity<List<Suppliers>> getAllSuppliers() {
        return ResponseEntity.ok(supplierService.findAll());
    }

    @Operation(summary = "Update a supplier")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateSupplier(@PathVariable Long id, @Valid @RequestBody UpdateSupplierDTO updateDto) {
        try {
            Suppliers updated = supplierService.update(id, updateDto);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @Operation(summary = "Upload a supplier file")
    @PostMapping(value = "/upload-archivo", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadSupplierFile(@RequestParam("file") MultipartFile file) {
        try {
            // El servicio maneja la lógica de guardado físico y registro en BD
            UploadFiles record = uploadFileService.saveFileAndRegister(file);
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "File uploaded", "data", record));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }
}