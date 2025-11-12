package com.konnectxd.workflow.application.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Hierarchical DTO representing entity tree structure from get-children-status API
 * Can represent ISO (root), SPOOL, or Part with their children
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HierarchicalEntityDto {

    @JsonProperty("entity_id")
    private String entityId;

    @JsonProperty("entity_type")
    private String entityType;

    @JsonProperty("id")
    private String id;

    @JsonProperty("type")
    private String type;

    @JsonProperty("status")
    private String status;

    @JsonProperty("children")
    private List<HierarchicalEntityDto> children;

    /**
     * Helper method to get the actual ID (handles both root entity_id and child id)
     */
    public String getActualId() {
        return id != null ? id : entityId;
    }

    /**
     * Helper method to get the actual type (handles both root entity_type and child type)
     */
    public String getActualType() {
        return type != null ? type : entityType;
    }
}
