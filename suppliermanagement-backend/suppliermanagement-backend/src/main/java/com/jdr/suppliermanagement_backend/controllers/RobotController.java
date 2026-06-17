package com.jdr.suppliermanagement_backend.controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.jdr.suppliermanagement_backend.models.Suppliers;
import com.jdr.suppliermanagement_backend.models.UploadFiles;
import com.jdr.suppliermanagement_backend.repositories.SupplierRepository;
import com.jdr.suppliermanagement_backend.repositories.UploadFilesRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/robot")
@Tag(name = "Robot RPA Controller", description = "Specific endpoints requested in Step 2 for Robot orchestration")
public class RobotController {

	@Autowired
	private UploadFilesRepository uploadFilesRepository;

	@Autowired
	private SupplierRepository supplierRepository;

	@Operation(summary = "1. Get next pending file", description = "Fetches the first file with 'LOADED' status and immediately changes its state to 'PROCESSING'.")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "File assigned successfully"),
			@ApiResponse(responseCode = "204", description = "No files found with 'LOADED' status"),
			@ApiResponse(responseCode = "500", description = "Internal server error") })
	@Transactional
	@GetMapping("/pending-file")
	public ResponseEntity<?> getPendingFile() {
		Map<String, Object> response = new HashMap<>();
		try {
			// Query records whose state is "LOADED"
			List<UploadFiles> loadedFiles = uploadFilesRepository.findByFileStateIgnoreCase("LOADED");

			if (loadedFiles.isEmpty()) {
				return ResponseEntity.status(HttpStatus.NO_CONTENT).build(); // 204 Standard REST
			}

			// Retrieve the first file from the list (the oldest one)
			UploadFiles fileToProcess = loadedFiles.get(0);

			// Change status immediately to PROCESSING to lock it
			fileToProcess.setFileState("PROCESSING");

			// Force immediate persistence to prevent race conditions
			UploadFiles lockedFile = uploadFilesRepository.saveAndFlush(fileToProcess);

			return ResponseEntity.status(HttpStatus.OK).body(lockedFile);

		} catch (Exception e) {
			response.put("error", "Error while fetching the pending file.");
			response.put("details", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@Operation(summary = "2. Bulk insert suppliers", description = "Receives an array of suppliers extracted by the robot, filters out duplicates to prevent transaction rollback, forces load type to AUTOMATIC, and performs batch insertion.")
	@ApiResponses(value = { @ApiResponse(responseCode = "201", description = "Suppliers successfully batch inserted"),
			@ApiResponse(responseCode = "400", description = "Invalid input data"),
			@ApiResponse(responseCode = "500", description = "Internal server error during batch insertion") })
	// ✅ ANOTACIÓN RESTAURADA: Sin esto, Python recibe un error 404 (Not Found) o
	// 405 (Method Not Allowed)
	@PostMapping("/bulk-insert")
	@Transactional
	public ResponseEntity<?> bulkInsert(@RequestBody List<Suppliers> suppliersList) {
		Map<String, Object> response = new HashMap<>();

		// 1. LOG DE ENTRADA: ¿Cuántos llegan realmente?
		System.out.println(">>> [DEBUG] bulkInsert recibido con: "
				+ (suppliersList != null ? suppliersList.size() : "NULL") + " elementos.");

		try {
			if (suppliersList == null || suppliersList.isEmpty()) {
				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Lista vacía");
			}

			List<Suppliers> validSuppliers = new ArrayList<>();
			int skippedCount = 0;

			for (Suppliers s : suppliersList) {
				// VERIFICACIÓN: ¿El NIT es null?
				if (s.getNitCompany() == null) {
					System.out.println(">>> [ADVERTENCIA] Registro con NIT null ignorado.");
					continue;
				}

				if (supplierRepository.existsByNitCompany(s.getNitCompany())) {
					skippedCount++;
				} else {
					s.setLoadType("AUTOMATIC");
					s.setRegistrationStatus("ACTIVE");
					validSuppliers.add(s);
				}
			}

			// 2. LOG DE ACCIÓN: ¿Qué vamos a guardar?
			System.out.println(">>> [DEBUG] Registros válidos a guardar: " + validSuppliers.size());

			if (!validSuppliers.isEmpty()) {
				supplierRepository.saveAll(validSuppliers);
				// FORZAR SINCRONIZACIÓN:
				supplierRepository.flush();
				System.out.println(">>> [DEBUG] Inserción completada con éxito.");
			}

			response.put("inserted", validSuppliers.size());
			response.put("skipped", skippedCount);
			return ResponseEntity.status(HttpStatus.CREATED).body(response);

		} catch (Exception e) {
			// 3. CAPTURA TOTAL DE ERROR:
			e.printStackTrace(); // Esto saldrá en la consola de Eclipse
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
		}
	}

	@Operation(summary = "3. Complete file processing", description = "Notifies that the robot finished processing, changing the file state to 'COMPLETED'.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "File status successfully updated to COMPLETED"),
			@ApiResponse(responseCode = "404", description = "File record not found"),
			@ApiResponse(responseCode = "500", description = "Internal server error") })
	@Transactional
	@PostMapping("/complete-file/{id}")
	public ResponseEntity<?> completeFile(@PathVariable("id") Long id) {
		Map<String, Object> response = new HashMap<>();
		try {
			java.util.Optional<UploadFiles> fileOptional = uploadFilesRepository.findById(id);

			if (!fileOptional.isPresent()) {
				response.put("error", "File record not found with ID: " + id);
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
			}

			UploadFiles completedFile = fileOptional.get();

			// Change final state to COMPLETED
			completedFile.setFileState("COMPLETED");

			// Immediate database flash
			UploadFiles updatedRecord = uploadFilesRepository.saveAndFlush(completedFile);

			response.put("message", "The file has been successfully marked as COMPLETED.");
			response.put("data", updatedRecord);

			return ResponseEntity.status(HttpStatus.OK).body(response);

		} catch (Exception e) {
			response.put("error", "Error trying to complete the file status.");
			response.put("details", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}
}