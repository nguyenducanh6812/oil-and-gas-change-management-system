package com.konnectxd.workflow.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Simplified DTO for any impacted item (spool, part, iso)
 * Uses composition pattern with properties map for type-specific fields
 * Used to store evaluated items with impact points in process variables
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SimplifiedItemDto {
    private String id;
    private String name;
    private String type; // "spool", "part", "iso"
    private String status;

    @JsonProperty("impactPoint")
    private String impactPoint;

    /**
     * Type-specific properties stored as key-value pairs
     * Examples:
     * - Spool: spoolNumber, isoNumber, systemNumber, systemName, moduleName, projectName
     * - Part: partNumber, isoNumber, systemNumber, systemName, moduleName, projectName
     * - ISO: isoNumber, systemNumber, systemName, moduleName, projectName
     */
//    private Map<String, Object> properties;

    @JsonProperty("evaluationError")
    private String evaluationError;
}
