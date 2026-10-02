package dev.gneto.file_converter_worker.repository;

import dev.gneto.file_converter_worker.model.ConversionJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConversionJobRepository extends JpaRepository<ConversionJob, Long> {
}
