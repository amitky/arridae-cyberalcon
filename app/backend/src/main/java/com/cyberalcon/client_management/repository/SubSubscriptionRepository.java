package com.cyberalcon.client_management.repository;

import com.cyberalcon.client_management.entity.SubSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SubSubscriptionRepository
        extends JpaRepository<SubSubscription, Long> {

    Optional<SubSubscription> findByCode(String code);

    Optional<SubSubscription> findByName(String name);
}
