package com.jdr.suppliermanagement_backend.repositories;

import com.jdr.suppliermanagement_backend.models.UploadFiles;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UploadFilesRepository extends JpaRepository<UploadFiles, Long> {
	// Repositorio base para gestionar el almacenamiento de metadatos de archivos
	List<UploadFiles> findByFileStateIgnoreCase(String fileState);

	Optional<UploadFiles> findFirstByFileStateOrderByUploadDateAsc(String string);
}