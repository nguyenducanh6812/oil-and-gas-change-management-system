package com.konnectxd.workflow.application.dto.request;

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
public class BatchAnalyzeImpactRequest {

    @JsonProperty("include_parts")
    private Boolean includeParts;

    @JsonProperty("include_spools")
    private Boolean includeSpools;

    @JsonProperty("iso_numbers")
    private List<String> isoNumbers;
}
