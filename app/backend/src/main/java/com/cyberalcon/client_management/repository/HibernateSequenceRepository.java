package com.cyberalcon.client_management.repository;

import com.cyberalcon.client_management.entity.HibernateSequence;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HibernateSequenceRepository
        extends JpaRepository<HibernateSequence, Long> {
}
