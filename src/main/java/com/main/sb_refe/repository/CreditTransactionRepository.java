package com.main.sb_refe.repository;

import com.main.sb_refe.entites.CreditTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CreditTransactionRepository extends JpaRepository<CreditTransaction,Long>{
}
