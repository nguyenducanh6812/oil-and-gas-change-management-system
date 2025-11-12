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
public class GetChildrenStatusRequest {

    @JsonProperty("entity_ids")
    private List<String> entityIds;
}
