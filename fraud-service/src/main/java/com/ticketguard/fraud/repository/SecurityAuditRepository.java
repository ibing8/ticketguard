package com.ticketguard.fraud.repository;

import com.ticketguard.fraud.model.entity.SecurityAuditLog;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SecurityAuditRepository extends ElasticsearchRepository<SecurityAuditLog, String> {
}