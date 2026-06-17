package com.jdr.suppliermanagement_backend.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "suppliers")
@Data
@NoArgsConstructor
public class Suppliers {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "The NIT or identification is required")
	@Column(name = "nit_company", unique = true, nullable = false, length = 50)
	private String nitCompany;

	@NotBlank(message = "The company name is required")
	@Column(name = "name_company", nullable = false, length = 255)
	private String nameCompany;

	@NotBlank(message = "The country is required")
	@Column(name = "country", nullable = false, length = 100)
	private String country;

	@Column(name = "load_type", nullable = false, length = 20)
	private String loadType; // "MANUAL" o "AUTOMATIC"

	@Column(name = "registration_status", nullable = false, length = 20)
	private String registrationStatus; // "ACTIVE" o "IDLE"

	@Column(name = "registration_date", nullable = false, updatable = false)
	private LocalDateTime registrationDate;

	@PrePersist
	protected void onCreate() {
		this.registrationDate = LocalDateTime.now();
	}
}