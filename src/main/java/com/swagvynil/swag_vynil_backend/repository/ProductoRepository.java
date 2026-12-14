package com.swagvynil.swag_vynil_backend.repository;

import com.swagvynil.swag_vynil_backend.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    long countByCategoriaId(Long categoriaId);

    boolean existsByCategoriaId(Long categoriaId);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

    Optional<Producto> findFirstByCategoriaIdOrderByIdAsc(Long categoriaId);

    List<Producto> findByCategoriaNombreIgnoreCase(String nombre);

    List<Producto> findByDescuentoGreaterThan(int descuento);
}