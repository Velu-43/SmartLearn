package com.smartlearn.repository;
import com.smartlearn.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    Optional<Certificate> findByUserIdAndCourseId(Long userId, Long courseId);
}
