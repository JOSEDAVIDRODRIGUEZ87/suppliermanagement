package com.jdr.suppliermanagement_backend.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component; // Cambiado a Component
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component // Al ser un componente, Spring lo registra y lo expone a todo el backend
public class FileStorageConfig implements CommandLineRunner {

	// Define la ruta base unificada
	private final Path rootLocation = Paths.get("uploads");

	@Override
	public void run(String... args) throws Exception {
		try {
			if (!Files.exists(rootLocation)) {
				Files.createDirectories(rootLocation); // createDirectories es más seguro que createDirectory
				System.out.println(">> [CONFIG] Folder 'uploads' successfully created for RPA file storage.");
			} else {
				System.out.println(">> [CONFIG] The 'uploads' folder already exists and is ready to operate.");
			}
		} catch (Exception e) {
			System.err.println(">> [ERROR] The storage folder could not be initialized: " + e.getMessage());
			throw new RuntimeException("Error initializing file storage", e);
		}
	}

	// Método utilitario público para que lo use el SupplierController
	public Path getRootLocation() {
		return this.rootLocation;
	}
}