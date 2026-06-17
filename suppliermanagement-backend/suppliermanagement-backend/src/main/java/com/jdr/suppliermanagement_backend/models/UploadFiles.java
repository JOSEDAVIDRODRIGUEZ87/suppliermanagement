package com.jdr.suppliermanagement_backend.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "upload_files")
@Data
@NoArgsConstructor
public class UploadFiles {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "file_name", length = 255)
	private String fileName;

	// CORREGIDO: Sincronizado con 'file_path' en PostgreSQL y 'filePath' en el JSON
	// de Python
	@Column(name = "file_path", length = 500)
	private String filePath;

	// Sincronizado para usar: 'LOADED', 'PROCESSING', 'COMPLETED'
	@Column(name = "file_state", nullable = false, length = 50)
	private String fileState;

	@Column(name = "upload_date", updatable = false)
	private LocalDateTime uploadDate;
	
	@Column(name = "processed_at")
    private LocalDateTime processedAt;
	
	@PrePersist
	protected void onCreate() {
		this.uploadDate = LocalDateTime.now();
	}
}