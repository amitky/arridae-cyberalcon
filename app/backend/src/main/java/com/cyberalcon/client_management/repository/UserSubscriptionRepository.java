package com.cyberalcon.client_management.repository;

import com.cyberalcon.client_management.entity.UserSubscription;
import com.cyberalcon.client_management.entity.UserSubscriptionId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserSubscriptionRepository
        extends JpaRepository<UserSubscription, UserSubscriptionId> {

    List<UserSubscription> findByUserId(Long userId);
}
