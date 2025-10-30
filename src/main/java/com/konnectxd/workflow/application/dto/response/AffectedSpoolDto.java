package com.konnectxd.workflow.application.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AffectedSpoolDto {
    private String id;
    private String type;
    private SpoolPropertiesDto properties;
}
