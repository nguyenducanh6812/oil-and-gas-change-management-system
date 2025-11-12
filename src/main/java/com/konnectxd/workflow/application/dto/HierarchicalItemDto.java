package com.konnectxd.workflow.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Hierarchical DTO for items with impact points
 * Maintains parent-child relationships (ISO → Spool → Part)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HierarchicalItemDto {

    private String id;

    private String type; // "ISO", "SPOOL", "Part"

    private String status;

    @JsonProperty("impactPoint")
    private String impactPoint;

    @JsonProperty("children")
    private List<HierarchicalItemDto> children;

    @JsonProperty("evaluationError")
    private String evaluationError;
}
