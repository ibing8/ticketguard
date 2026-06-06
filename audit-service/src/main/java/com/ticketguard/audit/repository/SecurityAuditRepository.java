package com.ticketguard.audit.repository;

import com.ticketguard.audit.model.entity.SecurityAuditLog;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SecurityAuditRepository extends ElasticsearchRepository<SecurityAuditLog, String> {
}