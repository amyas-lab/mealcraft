package com.example.demo.repository;

import com.example.demo.entity.BudgetTier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BudgetTierRepository extends JpaRepository<BudgetTier, Integer> {
    Optional<BudgetTier> findByCode(String code);
}
