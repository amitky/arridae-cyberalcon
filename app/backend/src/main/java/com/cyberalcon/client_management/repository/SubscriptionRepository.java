package com.cyberalcon.client_management.repository;

import com.cyberalcon.client_management.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    Optional<Subscription> findByCode(String code);

    Optional<Subscription> findByName(String name);
}
