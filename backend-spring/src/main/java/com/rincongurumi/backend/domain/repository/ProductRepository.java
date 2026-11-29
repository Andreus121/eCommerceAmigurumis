package com.rincongurumi.backend.domain.repository;

import com.rincongurumi.backend.domain.entity.Product;
import com.rincongurumi.backend.domain.enums.SaleMode;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySlug(String slug);

    List<Product> findByActiveTrueAndSaleMode(SaleMode saleMode);

    List<Product> findByActiveTrue();

    /**
     * Bloqueo pesimista para evitar doble venta del mismo amigurumi.
     * Se usa en el flujo de creación de órdenes READY_STOCK.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdForUpdate(Long id);
}
