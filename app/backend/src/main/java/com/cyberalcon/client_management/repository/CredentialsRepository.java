package com.cyberalcon.client_management.repository;

import com.cyberalcon.client_management.entity.Credentials;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CredentialsRepository extends JpaRepository<Credentials, Long> {

    List<Credentials> findByObjectIdAndObjectType(String objectId, String objectType);

    List<Credentials> findBySubscriptionCode(String subscriptionCode);
}
