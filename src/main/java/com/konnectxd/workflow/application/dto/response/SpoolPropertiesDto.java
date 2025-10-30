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
public class SpoolPropertiesDto {

    private String id;
    private String label;

    @JsonProperty("project_number")
    private String projectNumber;

    @JsonProperty("project_name")
    private String projectName;

    @JsonProperty("module_name")
    private String moduleName;

    @JsonProperty("system_number")
    private Integer systemNumber;

    @JsonProperty("system_name")
    private String systemName;

    @JsonProperty("iso_number")
    private String isoNumber;

    @JsonProperty("spool_number")
    private String spoolNumber;

    @JsonProperty("latest_status")
    private String latestStatus;
}
