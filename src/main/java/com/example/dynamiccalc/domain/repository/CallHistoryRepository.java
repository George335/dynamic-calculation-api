package com.example.dynamiccalc.domain.repository;

import com.example.dynamiccalc.domain.entity.CallHistory;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositorio reactivo para la entidad CallHistory.
 * Utiliza R2DBC para operaciones asincrónicas en la base de datos.
 */
@Repository
public interface CallHistoryRepository extends ReactiveCrudRepository<CallHistory, String> {

}
