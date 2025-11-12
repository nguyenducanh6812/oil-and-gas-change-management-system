package com.konnectxd.workflow.application.client;

import com.konnectxd.workflow.application.dto.request.BatchAnalyzeImpactRequest;
import com.konnectxd.workflow.application.dto.request.GetChildrenStatusRequest;
import com.konnectxd.workflow.application.dto.response.HierarchicalEntityDto;
import com.konnectxd.workflow.application.dto.response.ImpactAnalysisResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * Feign client for Impact Analysis API
 * This client provides declarative REST client interface for calling the external Python API
 */
@FeignClient(
    name = "impact-analysis-api",
    url = "${impact.analysis.api.url:http://localhost:8000}",
    path = "/api/v1"
)
public interface ImpactAnalysisClient {

    /**
     * Calls the batch analyze impact endpoint
     *
     * @param request The request containing ISO numbers and inclusion flags
     * @return ImpactAnalysisResponse containing affected spools, parts, and metadata
     */
    @PostMapping("/batch-analyze-impact")
    ImpactAnalysisResponse batchAnalyzeImpact(@RequestBody BatchAnalyzeImpactRequest request);

    /**
     * Calls the get children status endpoint to retrieve hierarchical entity structure
     *
     * @param request The request containing entity IDs
     * @return List of hierarchical entities with their children (ISO → Spool → Part tree)
     */
    @PostMapping("/get-children-status")
    List<HierarchicalEntityDto> getChildrenStatus(@RequestBody GetChildrenStatusRequest request);
}
