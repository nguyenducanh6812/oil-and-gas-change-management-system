package com.konnectxd.workflow.application.service;

import com.konnectxd.workflow.application.client.ImpactAnalysisClient;
import com.konnectxd.workflow.application.dto.request.BatchAnalyzeImpactRequest;
import com.konnectxd.workflow.application.dto.request.GetChildrenStatusRequest;
import com.konnectxd.workflow.application.dto.response.HierarchicalEntityDto;
import com.konnectxd.workflow.application.dto.response.ImpactAnalysisResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * Service layer for handling impact analysis business logic
 * This service integrates with the external Impact Analysis API via Feign client
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImpactAnalysisService {

    private final ImpactAnalysisClient impactAnalysisClient;

    /**
     * Analyzes the impact of changes for a given ISO number
     *
     * @param isoNumber The ISO number to analyze
     * @return ImpactAnalysisResponse containing affected spools, parts, and metadata
     * @throws RuntimeException if the API call fails
     */
    public ImpactAnalysisResponse analyzeBatchImpact(String isoNumber) {
        log.info("Starting impact analysis for ISO number: {}", isoNumber);

        try {
            // Build request
            BatchAnalyzeImpactRequest request = BatchAnalyzeImpactRequest.builder()
                    .includeParts(true)
                    .includeSpools(true)
                    .isoNumbers(Collections.singletonList(isoNumber))
                    .build();

            log.info("Calling impact analysis API with request: {}", request);

            // Call external API via Feign client
            ImpactAnalysisResponse response = impactAnalysisClient.batchAnalyzeImpact(request);

            // Log summary
            if (response != null && response.getCamundaVariables() != null) {
                log.info("Impact Analysis Summary - Severity: {}, Requires Approval: {}, Total Impact: {}",
                        response.getCamundaVariables().getImpactSeverity(),
                        response.getCamundaVariables().getRequiresApproval(),
                        response.getCamundaVariables().getTotalImpactCount());
            }

            log.info("Impact analysis completed successfully for ISO: {}", isoNumber);
            return response;

        } catch (Exception e) {
            log.error("Error calling impact analysis API for ISO {}: {}", isoNumber, e.getMessage(), e);
            throw new RuntimeException("Failed to analyze impact for ISO: " + isoNumber, e);
        }
    }

    /**
     * Gets hierarchical children status for a given ISO number
     *
     * @param isoNumber The ISO number to retrieve children for
     * @return List of hierarchical entities (ISO → Spool → Part tree structure)
     * @throws RuntimeException if the API call fails
     */
    public List<HierarchicalEntityDto> getChildrenStatus(String isoNumber) {
        log.info("Getting children status for ISO number: {}", isoNumber);

        try {
            // Build request
            GetChildrenStatusRequest request = GetChildrenStatusRequest.builder()
                    .entityIds(Collections.singletonList(isoNumber))
                    .build();

            log.info("Calling get-children-status API with request: {}", request);

            // Call external API via Feign client
            List<HierarchicalEntityDto> response = impactAnalysisClient.getChildrenStatus(request);

            // Log summary
            if (response != null && !response.isEmpty()) {
                log.info("Retrieved {} root entities with hierarchical children", response.size());
                response.forEach(entity -> logHierarchySummary(entity, 0));
            }

            log.info("Children status retrieval completed successfully for ISO: {}", isoNumber);
            return response;

        } catch (Exception e) {
            log.error("Error calling get-children-status API for ISO {}: {}", isoNumber, e.getMessage(), e);
            throw new RuntimeException("Failed to get children status for ISO: " + isoNumber, e);
        }
    }

    /**
     * Helper method to log hierarchy summary recursively
     */
    private void logHierarchySummary(HierarchicalEntityDto entity, int level) {
        String indent = "  ".repeat(level);
        log.info("{}|- {} ({}): {}", indent, entity.getActualId(), entity.getActualType(), entity.getStatus());

        if (entity.getChildren() != null && !entity.getChildren().isEmpty()) {
            log.info("{}  Children: {}", indent, entity.getChildren().size());
            entity.getChildren().forEach(child -> logHierarchySummary(child, level + 1));
        }
    }
}
