package com.jdr.suppliermanagement_backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.jdr.suppliermanagement_backend.models.Suppliers;
import com.jdr.suppliermanagement_backend.services.SupplierService;
import com.jdr.suppliermanagement_backend.services.UploadFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/robot")
@Tag(name = "Robot RPA Controller", description = "Endpoints for automated integration")
public class RobotController {

	@Autowired
	private UploadFileService uploadFileService;

	@Autowired
	private SupplierService supplierService;

	@Operation(summary = "1. Get next pending file")
	@GetMapping("/pending-file")
	public ResponseEntity<?> getPendingFile() {
		var file = uploadFileService.getAndLockNextFile();
		return (file != null) ? ResponseEntity.ok(file) : ResponseEntity.noContent().build();
	}

	@Operation(summary = "2. Bulk insert suppliers")
	@PostMapping("/bulk-insert")
	public ResponseEntity<?> bulkInsert(@RequestBody List<Suppliers> suppliersList) {
		try {
			Map<String, Integer> result = supplierService.processBulkInsert(suppliersList);
			return ResponseEntity.status(HttpStatus.CREATED).body(result);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
		}
	}

	@Operation(summary = "3. Complete file processing")
	@PostMapping("/complete-file/{id}")
	public ResponseEntity<?> completeFile(@PathVariable Long id) {
		try {
			uploadFileService.markAsCompleted(id);
			return ResponseEntity.ok(Map.of("message", "File marked as COMPLETED"));
		} catch (RuntimeException e) {
			// Devuelve 404 si el archivo no existe
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
		}
	}
}