package com.konnectxd.workflow.application.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CamundaVariablesDto {

    @JsonProperty("impactSeverity")
    private String impactSeverity;

    @JsonProperty("requiresApproval")
    private Boolean requiresApproval;

    @JsonProperty("affectedISOCount")
    private Integer affectedISOCount;

    @JsonProperty("affectedSpoolCount")
    private Integer affectedSpoolCount;

    @JsonProperty("affectedPartCount")
    private Integer affectedPartCount;

    @JsonProperty("totalImpactCount")
    private Integer totalImpactCount;

    private String outcome;
}
