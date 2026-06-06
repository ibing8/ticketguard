package com.ticketguard.fraud.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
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
    private String eventType;

    @Field(type = FieldType.Text, analyzer = "standard")
    private String detailedReason;

    @Field(type = FieldType.Ip)
    private String sourceIp;

    @Field(type = FieldType.Date)
    private Instant timestamp;

    public SecurityAuditLog() {}

    public SecurityAuditLog(String eventType, String detailedReason, String sourceIp) {
        this.eventType = eventType;
        this.detailedReason = detailedReason;
        this.sourceIp = sourceIp;
        this.timestamp = Instant.now();
    }
}