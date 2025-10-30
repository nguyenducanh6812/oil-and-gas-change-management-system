package com.konnectxd.workflow.application.service;

import com.konnectxd.workflow.application.client.ImpactAnalysisClient;
import com.konnectxd.workflow.application.dto.request.BatchAnalyzeImpactRequest;
import com.konnectxd.workflow.application.dto.response.ImpactAnalysisResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;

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
}
