package com.konnectxd.workflow.application.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImpactAnalysisResponse {

    @JsonProperty("total_affected_isos")
    private Integer totalAffectedIsos;

    @JsonProperty("total_affected_spools")
    private Integer totalAffectedSpools;

    @JsonProperty("total_affected_parts")
    private Integer totalAffectedParts;

    @JsonProperty("total_impact_count")
    private Integer totalImpactCount;

    private String severity;

    @JsonProperty("requires_approval")
    private Boolean requiresApproval;

    @JsonProperty("estimated_cost_impact")
    private Double estimatedCostImpact;

    @JsonProperty("estimated_schedule_impact_days")
    private Integer estimatedScheduleImpactDays;

    @JsonProperty("affected_lines")
    private List<Object> affectedLines;

    @JsonProperty("affected_isos")
    private List<AffectedEntityDto> affectedIsos;

    @JsonProperty("affected_spools")
    private List<AffectedEntityDto> affectedSpools;

    @JsonProperty("affected_parts")
    private List<AffectedEntityDto> affectedParts;

    @JsonProperty("impact_hierarchy")
    private List<Object> impactHierarchy;

    @JsonProperty("analysis_timestamp")
    private String analysisTimestamp;

    @JsonProperty("analysis_method")
    private String analysisMethod;

    @JsonProperty("camunda_variables")
    private CamundaVariablesDto camundaVariables;
}
