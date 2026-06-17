package com.jdr.suppliermanagement_backend.repositories;

import com.jdr.suppliermanagement_backend.models.Suppliers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SupplierRepository extends JpaRepository<Suppliers, Long> {

	boolean existsByNitCompany(String nitCompany);

	// Método para traer todos los registros ordenados por fecha de creación
	// descendente
	List<Suppliers> findAllByOrderByRegistrationDateDesc();
}