package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ApplianceRepository extends JpaRepository<Appliance, Long>, JpaSpecificationExecutor<Appliance> {

    @EntityGraph(attributePaths = {"manufacturer"})
    @Override
    Page<Appliance> findAll(Specification<Appliance> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"manufacturer"})
    Page<Appliance> findAllByOrderByIdDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"manufacturer"})
    Page<Appliance> findByCategory(Category category, Pageable pageable);

    @EntityGraph(attributePaths = {"manufacturer"})
    Page<Appliance> findByPowerType(PowerType powerType, Pageable pageable);

    @EntityGraph(attributePaths = {"manufacturer"})
    Page<Appliance> findByManufacturerId(Long manufacturerId, Pageable pageable);

    @Query("""
            SELECT a FROM Appliance a
            JOIN FETCH a.manufacturer
            WHERE a.id = :id
            """)
    Optional<Appliance> findDetailedById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"manufacturer"})
    @Query("""
            SELECT a FROM Appliance a
            WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(a.model) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(a.characteristic) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    Page<Appliance> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    @EntityGraph(attributePaths = {"manufacturer"})
    List<Appliance> findAllByIdIn(Collection<Long> ids);

    boolean existsByManufacturerId(Long manufacturerId);
}