package com.konnectxd.workflow.application.service;

import com.konnectxd.workflow.application.dto.SimplifiedSpoolDto;
import com.konnectxd.workflow.application.dto.response.AffectedSpoolDto;
import com.konnectxd.workflow.application.dto.response.ImpactAnalysisResponse;
import com.konnectxd.workflow.application.dto.response.SpoolPropertiesDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.dmn.engine.DmnDecisionTableResult;
import org.camunda.bpm.engine.DecisionService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for evaluating spool impacts using DMN decision tables
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SpoolEvaluationService {

    private final DecisionService decisionService;

    /**
     * Evaluates each affected spool and creates simplified DTOs with impact points
     *
     * @param impactAnalysisResponse The response from impact analysis API
     * @return List of simplified spool DTOs with impact points
     */
    public List<SimplifiedSpoolDto> evaluateSpools(ImpactAnalysisResponse impactAnalysisResponse) {
        List<SimplifiedSpoolDto> simplifiedSpools = new ArrayList<>();

        if (impactAnalysisResponse == null || impactAnalysisResponse.getAffectedSpools() == null) {
            log.warn("No affected spools to evaluate");
            return simplifiedSpools;
        }

        List<AffectedSpoolDto> affectedSpools = impactAnalysisResponse.getAffectedSpools();
        log.info("Evaluating {} affected spools", affectedSpools.size());

        for (AffectedSpoolDto spool : affectedSpools) {
            try {
                SimplifiedSpoolDto simplifiedSpool = evaluateSpool(spool);
                simplifiedSpools.add(simplifiedSpool);
            } catch (Exception e) {
                log.error("Error evaluating spool {}: {}", spool.getId(), e.getMessage(), e);
                // Add spool with error
                simplifiedSpools.add(createErrorSpool(spool, e.getMessage()));
            }
        }

        log.info("Successfully evaluated {} spools with impact points", simplifiedSpools.size());
        return simplifiedSpools;
    }

    /**
     * Evaluates a single spool using DMN decision table
     *
     * @param spool The affected spool to evaluate
     * @return Simplified spool DTO with impact point
     */
    private SimplifiedSpoolDto evaluateSpool(AffectedSpoolDto spool) {
        SpoolPropertiesDto properties = spool.getProperties();

        if (properties == null || properties.getLatestStatus() == null) {
            log.warn("Spool {} missing properties or latest status", spool.getId());
            return createErrorSpool(spool, "Missing properties or latest status");
        }

        String latestStatus = properties.getLatestStatus();
        String spoolId = spool.getId();

        log.info("Evaluating spool: {} with status: {}", spoolId, latestStatus);

        // Prepare decision input for DMN table
        Map<String, Object> decisionInput = new HashMap<>();
        decisionInput.put("latestStatus", latestStatus);

        // Evaluate using DMN decision table
        DmnDecisionTableResult result = decisionService.evaluateDecisionTableByKey(
                "Decision_SpoolEvaluationTable",
                decisionInput
        );

        // Get impact point from decision result as String
        Object impactPointObj = result.getSingleEntry();
        String impactPoint = impactPointObj != null ? impactPointObj.toString() : "unknown";

        log.info("Spool {} assigned impactPoint: {}", spoolId, impactPoint);

        // Build simplified DTO
        return SimplifiedSpoolDto.builder()
                .id(spoolId)
                .name(properties.getLabel() != null ? properties.getLabel() : spoolId)
                .status(latestStatus)
                .impactPoint(impactPoint)
                .isoNumber(properties.getIsoNumber())
                .projectName(properties.getProjectName())
                .moduleName(properties.getModuleName())
                .systemName(properties.getSystemName())
                .systemNumber(properties.getSystemNumber())
                .spoolNumber(properties.getSpoolNumber())
                .build();
    }

    /**
     * Creates a simplified spool DTO with error information
     *
     * @param spool The affected spool
     * @param errorMessage The error message
     * @return Simplified spool DTO with error
     */
    private SimplifiedSpoolDto createErrorSpool(AffectedSpoolDto spool, String errorMessage) {
        SpoolPropertiesDto properties = spool.getProperties();

        return SimplifiedSpoolDto.builder()
                .id(spool.getId())
                .name(properties != null && properties.getLabel() != null ? properties.getLabel() : spool.getId())
                .status(properties != null ? properties.getLatestStatus() : "UNKNOWN")
                .impactPoint("unknown")
                .evaluationError(errorMessage)
                .build();
    }
}
