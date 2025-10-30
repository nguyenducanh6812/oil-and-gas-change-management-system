package com.konnectxd.workflow.process.construction;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.konnectxd.workflow.application.dto.SimplifiedSpoolDto;
import com.konnectxd.workflow.application.dto.response.ImpactAnalysisResponse;
import com.konnectxd.workflow.application.service.ImpactAnalysisService;
import com.konnectxd.workflow.application.service.SpoolEvaluationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Camunda JavaDelegate for analyzing spool impacts
 * This is the process layer that integrates with Camunda BPMN
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SpoolImpactAnalysService implements JavaDelegate {

    private final ImpactAnalysisService impactAnalysisService;
    private final SpoolEvaluationService spoolEvaluationService;
    private final ObjectMapper objectMapper;

    @Override
    public void execute(DelegateExecution delegateExecution) throws Exception {
        log.info("Spool Impact Analysis triggered for businessKey: {}", delegateExecution.getBusinessKey());

        // Get the isoNumberChanged from process variables
        String isoNumberChanged = (String) delegateExecution.getVariable("isoNumberChanged");
        log.info("ISO Number Changed: {}", isoNumberChanged);

        if (isoNumberChanged == null || isoNumberChanged.isEmpty()) {
            log.warn("isoNumberChanged is null or empty, skipping impact analysis");
            return;
        }

        try {
            // Step 1: Call impact analysis API via application service
            ImpactAnalysisResponse impactResponse = impactAnalysisService.analyzeBatchImpact(isoNumberChanged);

            // Step 2: Evaluate spools and get simplified DTOs with impact points
            List<SimplifiedSpoolDto> simplifiedSpools = spoolEvaluationService.evaluateSpools(impactResponse);

            // Step 3: Convert to JSON and store in process variable
            String simplifiedSpoolsJson = objectMapper.writeValueAsString(simplifiedSpools);
            delegateExecution.setVariable("impactedSpools", simplifiedSpoolsJson);

            log.info("Stored {} simplified spools with impact points in process variable", simplifiedSpools.size());
            log.info("Simplified spools data size: {} characters", simplifiedSpoolsJson.length());

        } catch (Exception e) {
            log.error("Error during spool impact analysis: {}", e.getMessage(), e);
            delegateExecution.setVariable("impactAnalysisError", e.getMessage());
            throw e;
        }
    }
}
