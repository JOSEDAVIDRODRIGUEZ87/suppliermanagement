package com.jdr.suppliermanagement_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UpdateSupplierDTO {

	@NotBlank(message = "The company name is required")
	private String nameCompany;

	@NotBlank(message = "The registration status is required")
	@Pattern(regexp = "^(ACTIVE|IDLE)$", message = "The status must be either ACTIVE or IDLE")
	private String registrationStatus;
}