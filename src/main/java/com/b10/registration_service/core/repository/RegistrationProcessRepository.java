package com.b10.registration_service.core.repository;

import com.b10.registration_service.core.entity.AggregateRegistrationProcessEntity;
import com.b10.registration_service.core.fsm.state.RegistrationState;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationProcessRepository extends CrudRepository<AggregateRegistrationProcessEntity, String> {

    /**
     * Найти процессы по business_id
     */
    List<AggregateRegistrationProcessEntity> findByBusinessId(String businessId);

    /**
     * Найти процессы по user_id
     */
    List<AggregateRegistrationProcessEntity> findByUserId(String userId);

    /**
     * Найти процессы по состоянию
     */
    List<AggregateRegistrationProcessEntity> findByCurrentState(RegistrationState currentState);

    /**
     * Найти процессы по business_id и user_id
     */
    List<AggregateRegistrationProcessEntity> findByBusinessIdAndUserId(String businessId, String userId);

    /**
     * Найти активные процессы (не в состоянии FINISHED)
     */
    @Query("SELECT * FROM registration_process WHERE current_state != 'FINISHED'")
    List<AggregateRegistrationProcessEntity> findActiveProcesses();

    /**
     * Найти процессы созданные после определенной даты
     */
    List<AggregateRegistrationProcessEntity> findByCreatedAtAfter(LocalDateTime createdAt);

    /**
     * Найти процессы обновленные после определенной даты
     */
    List<AggregateRegistrationProcessEntity> findByUpdatedAtAfter(LocalDateTime updatedAt);

    /**
     * Найти процессы по версии процесса
     */
    List<AggregateRegistrationProcessEntity> findByProcessVersion(String processVersion);

    /**
     * Найти последний процесс для бизнеса
     */
    @Query("SELECT * FROM registration_process WHERE business_id = :businessId ORDER BY created_at DESC LIMIT 1")
    Optional<AggregateRegistrationProcessEntity> findLatestByBusinessId(@Param("businessId") String businessId);

    /**
     * Посчитать процессы в определенном состоянии
     */
    long countByCurrentState(RegistrationState currentState);

    /**
     * Найти "висячие" процессы (не обновлялись долгое время)
     */
    @Query("SELECT * FROM registration_process WHERE updated_at < :threshold AND current_state != 'FINISHED'")
    List<AggregateRegistrationProcessEntity> findStaleProcesses(@Param("threshold") LocalDateTime threshold);

    /**
     * Поиск по переменной в JSON (PostgreSQL specific)
     */
    @Query("SELECT * FROM registration_process WHERE variables->>'operatorId' = :operatorId")
    List<AggregateRegistrationProcessEntity> findByOperatorId(@Param("operatorId") String operatorId);

    /**
     * Поиск процессов с определенной переменной
     */
    @Query("SELECT * FROM registration_process WHERE variables ? :variableName")
    List<AggregateRegistrationProcessEntity> findByVariableExists(@Param("variableName") String variableName);
}
