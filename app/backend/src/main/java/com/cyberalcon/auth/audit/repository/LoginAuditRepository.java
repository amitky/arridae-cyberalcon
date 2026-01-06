package com.cyberalcon.auth.audit.repository;

import com.cyberalcon.auth.audit.entity.LoginAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoginAuditRepository extends JpaRepository<LoginAudit, Long> {

}
