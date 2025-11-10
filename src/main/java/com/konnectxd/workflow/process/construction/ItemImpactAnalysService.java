package com.konnectxd.workflow.process.construction;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.konnectxd.workflow.application.dto.SimplifiedItemDto;
import com.konnectxd.workflow.application.dto.response.ImpactAnalysisResponse;
import com.konnectxd.workflow.application.service.ImpactAnalysisService;
import com.konnectxd.workflow.application.service.ItemEvaluationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Camunda JavaDelegate for analyzing impacts on all types of items (spools, parts, isos)
 * This is the process layer that integrates with Camunda BPMN
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ItemImpactAnalysService implements JavaDelegate {

    private final ImpactAnalysisService impactAnalysisService;
    private final ItemEvaluationService itemEvaluationService;
    private final ObjectMapper objectMapper;

    @Override
    public void execute(DelegateExecution delegateExecution) throws Exception {
        log.info("Item Impact Analysis triggered for businessKey: {}", delegateExecution.getBusinessKey());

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

            // Step 2: Evaluate ALL items (spools, parts, isos) and get simplified DTOs with impact points
            List<SimplifiedItemDto> simplifiedItems = itemEvaluationService.evaluateAllItems(impactResponse);

            // Step 3: Convert to JSON and store in process variable
            String simplifiedItemsJson = objectMapper.writeValueAsString(simplifiedItems);
            delegateExecution.setVariable("impactedItems", simplifiedItemsJson);

            log.info("Stored {} simplified items with impact points in process variable", simplifiedItems.size());
            log.info("Simplified items data size: {} characters", simplifiedItemsJson.length());

            // Step 4: Store summary statistics
            long spoolCount = simplifiedItems.stream().filter(i -> "spool".equals(i.getType())).count();
            long partCount = simplifiedItems.stream().filter(i -> "part".equals(i.getType())).count();
            long isoCount = simplifiedItems.stream().filter(i -> "iso".equals(i.getType())).count();

            delegateExecution.setVariable("impactedSpoolCount", spoolCount);
            delegateExecution.setVariable("impactedPartCount", partCount);
            delegateExecution.setVariable("impactedIsoCount", isoCount);

            log.info("Impact summary - Spools: {}, Parts: {}, ISOs: {}", spoolCount, partCount, isoCount);

        } catch (Exception e) {
            log.error("Error during item impact analysis: {}", e.getMessage(), e);
            delegateExecution.setVariable("impactAnalysisError", e.getMessage());
            throw e;
        }
    }
}
