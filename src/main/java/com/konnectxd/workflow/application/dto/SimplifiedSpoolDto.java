package com.konnectxd.workflow.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SimplifiedSpoolDto {
    private String id;
    private String name;
    private String status;

    @JsonProperty("impactPoint")
    private String impactPoint;

    @JsonProperty("isoNumber")
    private String isoNumber;

    @JsonProperty("projectName")
    private String projectName;

    @JsonProperty("moduleName")
    private String moduleName;

    @JsonProperty("systemName")
    private String systemName;

    @JsonProperty("systemNumber")
    private Integer systemNumber;

    @JsonProperty("spoolNumber")
    private String spoolNumber;

    @JsonProperty("evaluationError")
    private String evaluationError;
}
