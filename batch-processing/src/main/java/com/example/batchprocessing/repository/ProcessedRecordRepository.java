package com.example.batchprocessing.repository;

import com.example.batchprocessing.entity.ProcessedRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ProcessedRecordRepository extends JpaRepository<ProcessedRecord, Long> {

    List<ProcessedRecord> findBySourceFileOrderByRowNumberAsc(String sourceFile);

    @Modifying
    @Transactional
    @Query("delete from ProcessedRecord record where record.sourceFile = :sourceFile")
    void deleteBySourceFile(@Param("sourceFile") String sourceFile);

    long countBySourceFile(String sourceFile);

    long countBySourceFileAndStatus(String sourceFile, String status);
}
