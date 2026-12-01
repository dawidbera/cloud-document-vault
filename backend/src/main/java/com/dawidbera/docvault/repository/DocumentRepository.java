package com.dawidbera.docvault.repository;

import com.dawidbera.docvault.model.DocumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA repository for document metadata records.
 */
public interface DocumentRepository extends JpaRepository<DocumentEntity, UUID> {

    /**
     * Lists all documents ordered from newest to oldest upload timestamp.
     *
     * @return ordered list of document metadata entities
     */
    List<DocumentEntity> findAllByOrderByUploadDateDesc();
}
