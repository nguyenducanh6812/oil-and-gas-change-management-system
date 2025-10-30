package com.konnectxd.workflow.application.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AffectedEntityDto {
    private String id;
    private String type;
    private Map<String, Object> properties;
}
