package com.rincongurumi.backend.repository;

import com.rincongurumi.backend.entity.Product;
import com.rincongurumi.backend.enums.SaleMode;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySlug(String slug);

    Optional<Product> findBySlugAndActiveTrue(String slug);

    boolean existsBySlug(String slug);

    List<Product> findByActiveTrueAndSaleMode(SaleMode saleMode);

    List<Product> findByActiveTrue();

    @Query(value = """
            SELECT * FROM products p
            WHERE p.active = TRUE
              AND (:mode IS NULL OR p.sale_mode = :mode)
              AND (:tag IS NULL OR :tag = ANY(p.tags))
              AND (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(p.description, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY p.created_at DESC
            """, nativeQuery = true)
    List<Product> findActiveFiltered(
            @Param("mode") String mode,
            @Param("tag") String tag,
            @Param("search") String search
    );

    /**
     * Bloqueo pesimista para evitar doble venta del mismo amigurumi.
     * Se usa en el flujo de creación de órdenes READY_STOCK.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdForUpdate(Long id);
}
