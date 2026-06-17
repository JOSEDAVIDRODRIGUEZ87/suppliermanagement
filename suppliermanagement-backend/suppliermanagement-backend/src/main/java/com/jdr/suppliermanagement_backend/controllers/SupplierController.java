package com.jdr.suppliermanagement_backend.controllers;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.util.StringUtils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.jdr.suppliermanagement_backend.models.Suppliers;
import com.jdr.suppliermanagement_backend.repositories.SupplierRepository;
import com.jdr.suppliermanagement_backend.repositories.UploadFilesRepository;
import com.jdr.suppliermanagement_backend.dto.UpdateSupplierDTO;
import com.jdr.suppliermanagement_backend.config.FileStorageConfig; // ✅ IMPORTACIÓN DETECTADA

import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import com.jdr.suppliermanagement_backend.models.UploadFiles;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/suppliers")
@Tag(name = "Supplier Controller", description = "Endpoints for manual management, supplier queries, and file uploads")
public class SupplierController {

	@Autowired
	private SupplierRepository supplierRepository;

	@Autowired
	private UploadFilesRepository uploadFilesRepository;

	// ✅ CONTROL DE CALIDAD: Inyección del componente de configuración centralizado
	@Autowired
	private FileStorageConfig fileStorageConfig;

	@Operation(summary = "Register a supplier manually", description = "Receives supplier data, forces MANUAL load type, and validates unique Tax ID.")
	@ApiResponses(value = { @ApiResponse(responseCode = "201", description = "Supplier registered successfully"),
			@ApiResponse(responseCode = "400", description = "The Tax ID is already registered or invalid fields"),
			@ApiResponse(responseCode = "409", description = "Conflict - Database integrity violation"),
			@ApiResponse(responseCode = "500", description = "Internal server error") })
	@PostMapping("/manual")
	public ResponseEntity<?> registerSupplierManually(@Valid @RequestBody Suppliers supplier) {
		Map<String, Object> response = new HashMap<>();
		try {
			if (supplierRepository.existsByNitCompany(supplier.getNitCompany())) {
				response.put("error", "The Tax ID is already registered.");
				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
			}

			supplier.setLoadType("MANUAL");

			if (supplier.getRegistrationStatus() == null
					|| (!supplier.getRegistrationStatus().equalsIgnoreCase("ACTIVE")
							&& !supplier.getRegistrationStatus().equalsIgnoreCase("IDLE"))) {
				supplier.setRegistrationStatus("ACTIVE");
			}

			Suppliers savedSupplier = supplierRepository.save(supplier);
			response.put("message", "Supplier registered successfully.");
			response.put("data", savedSupplier);

			return ResponseEntity.status(HttpStatus.CREATED).body(response);

		} catch (DataIntegrityViolationException e) {
			response.put("error", "A supplier with this Tax ID already exists.");
			return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
		} catch (Exception e) {
			response.put("error", "Internal server error.");
			response.put("details", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@Operation(summary = "Test endpoint", description = "Simple health check to verify if the controller is active.")
	@GetMapping("/test")
	public ResponseEntity<String> test() {
		return ResponseEntity.ok("Supplier Controller is running successfully.");
	}

	@Operation(summary = "Get all suppliers", description = "Returns a unified list of all suppliers ordered by registration date in descending order (newest first).")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "List of suppliers retrieved successfully"),
			@ApiResponse(responseCode = "500", description = "Internal server error") })
	@GetMapping
	public ResponseEntity<?> getAllSuppliers() {
		Map<String, Object> response = new HashMap<>();
		try {
			List<Suppliers> suppliersList = supplierRepository.findAllByOrderByRegistrationDateDesc();
			return ResponseEntity.status(HttpStatus.OK).body(suppliersList);
		} catch (Exception e) {
			response.put("error", "Internal server error while fetching suppliers.");
			response.put("details", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@Operation(summary = "Update a supplier's name and status", description = "Updates ONLY the name_company and registration_status of an existing supplier by its ID.")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Supplier updated successfully"),
			@ApiResponse(responseCode = "404", description = "Supplier not found"),
			@ApiResponse(responseCode = "400", description = "Invalid input data"),
			@ApiResponse(responseCode = "500", description = "Internal server error") })
	@PutMapping("/{id}")
	public ResponseEntity<?> updateSupplier(@PathVariable Long id, @Valid @RequestBody UpdateSupplierDTO updateDto) {
		Map<String, Object> response = new HashMap<>();
		try {
			java.util.Optional<Suppliers> supplierOptional = supplierRepository.findById(id);

			if (!supplierOptional.isPresent()) {
				response.put("error", "Supplier not found with ID: " + id);
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
			}

			Suppliers existingSupplier = supplierOptional.get();
			existingSupplier.setNameCompany(updateDto.getNameCompany());
			existingSupplier.setRegistrationStatus(updateDto.getRegistrationStatus());

			Suppliers updatedSupplier = supplierRepository.save(existingSupplier);
			return ResponseEntity.status(HttpStatus.OK).body(updatedSupplier);

		} catch (Exception e) {
			response.put("error", "Internal server error while updating the supplier.");
			response.put("details", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@Operation(summary = "Upload a supplier file (Excel/CSV)", description = "Receives a multipart file, saves it into a local directory, and logs it in the database with 'LOADED' status.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "201", description = "File uploaded and registered successfully"),
			@ApiResponse(responseCode = "400", description = "The file is empty or missing"),
			@ApiResponse(responseCode = "500", description = "Internal server error saving the file") })
	@PostMapping(value = "/upload-archivo", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> uploadSupplierFile(@RequestParam("file") MultipartFile file) {
		Map<String, Object> response = new HashMap<>();

		if (file.isEmpty()) {
			response.put("error", "The file is required and cannot be empty.");
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
		}

		try {
			// ✅ CORRECCIÓN DE ACOPLAMIENTO: Extraemos la localización unificada de tu
			// FileStorageConfig
			Path rootLocation = fileStorageConfig.getRootLocation();
			if (!Files.exists(rootLocation)) {
				Files.createDirectories(rootLocation);
			}

			String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
			String cleanFileName = System.currentTimeMillis() + "_" + originalFileName;
			Path destinationFile = rootLocation.resolve(cleanFileName).normalize().toAbsolutePath();

			Files.copy(file.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);

			UploadFiles uploadFileRecord = new UploadFiles();
			uploadFileRecord.setFileName(originalFileName);

			// Se mapea la propiedad filePath exacta que requiere el robot RPA
			uploadFileRecord.setFilePath(destinationFile.toString());
			uploadFileRecord.setFileState("LOADED");

			UploadFiles savedRecord = uploadFilesRepository.save(uploadFileRecord);

			response.put("message", "File uploaded and registered successfully.");
			response.put("data", savedRecord);

			return ResponseEntity.status(HttpStatus.CREATED).body(response);

		} catch (Exception e) {
			response.put("error", "An error occurred while uploading the file.");
			response.put("details", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}
}