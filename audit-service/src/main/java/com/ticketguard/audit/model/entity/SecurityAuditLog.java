package com.ticketguard.audit.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import java.time.Instant;

@Document(indexName = "security_audit_logs")
@Data
@AllArgsConstructor
public class SecurityAuditLog {
    @Id
    private String id;

    @Field(type = FieldType.Keyword)
    private String orderId;

    @Field(type = FieldType.Keyword)
    private String status;

    @Field(type = FieldType.Text)
    private String details;

    private Instant timestamp;

    public SecurityAuditLog() {}

    public SecurityAuditLog(String orderId, String status, String details) {
        this.orderId = orderId;
        this.status = status;
        this.details = details;
        this.timestamp = Instant.now();
    }
}