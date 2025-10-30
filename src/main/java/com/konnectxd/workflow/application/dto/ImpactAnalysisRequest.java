package com.konnectxd.workflow.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImpactAnalysisRequest {
    private Boolean includeParts;
    private Boolean includeSpools;
    private List<String> isoNumbers;
}
