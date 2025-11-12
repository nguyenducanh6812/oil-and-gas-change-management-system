package com.konnectxd.workflow.process.construction;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.konnectxd.workflow.application.dto.HierarchicalItemDto;
import com.konnectxd.workflow.application.dto.response.HierarchicalEntityDto;
import com.konnectxd.workflow.application.service.ImpactAnalysisService;
import com.konnectxd.workflow.application.service.ItemEvaluationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.camunda.spin.json.SpinJsonNode;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.camunda.spin.Spin.JSON;

/**
 * Camunda JavaDelegate for analyzing impacts on items using hierarchical structure
 * This is the process layer that integrates with Camunda BPMN
 * Uses get-children-status API to retrieve and evaluate ISO → Spool → Part hierarchy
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
            // Step 1: Call get-children-status API to retrieve hierarchical structure
            List<HierarchicalEntityDto> hierarchicalEntities = impactAnalysisService.getChildrenStatus(isoNumberChanged);

            // Step 2: Evaluate hierarchical items and assign impact points using DMN
            List<HierarchicalItemDto> hierarchicalItems = itemEvaluationService.evaluateHierarchicalItems(hierarchicalEntities);

            // Step 3: Convert to JSON object and store in process variable using Camunda Spin
            String jsonString = objectMapper.writeValueAsString(hierarchicalItems);
            SpinJsonNode hierarchicalItemsJson = JSON(jsonString);
            delegateExecution.setVariable("impactedItemsHierarchy", hierarchicalItemsJson);

            log.info("Stored {} hierarchical items with impact points in process variable as JSON object", hierarchicalItems.size());
            log.info("Hierarchical items data size: {} characters", jsonString.length());

            // Step 4: Calculate and store summary statistics by traversing the hierarchy
            ItemCounts counts = countItemsRecursively(hierarchicalItems);

            delegateExecution.setVariable("impactedIsoCount", counts.isoCount);
            delegateExecution.setVariable("impactedSpoolCount", counts.spoolCount);
            delegateExecution.setVariable("impactedPartCount", counts.partCount);
            delegateExecution.setVariable("totalImpactedItems", counts.getTotalCount());

            log.info("Impact summary - ISOs: {}, Spools: {}, Parts: {}, Total: {}",
                    counts.isoCount, counts.spoolCount, counts.partCount, counts.getTotalCount());

        } catch (Exception e) {
            log.error("Error during item impact analysis: {}", e.getMessage(), e);
            delegateExecution.setVariable("impactAnalysisError", e.getMessage());
            throw e;
        }
    }

    /**
     * Recursively counts items by type in the hierarchical structure
     */
    private ItemCounts countItemsRecursively(List<HierarchicalItemDto> items) {
        ItemCounts counts = new ItemCounts();
        if (items != null) {
            for (HierarchicalItemDto item : items) {
                countItem(item, counts);
            }
        }
        return counts;
    }

    /**
     * Recursively counts a single item and its children
     */
    private void countItem(HierarchicalItemDto item, ItemCounts counts) {
        if (item == null) return;

        // Count this item based on its type
        String type = item.getType() != null ? item.getType().toLowerCase() : "";
        switch (type) {
            case "iso":
                counts.isoCount++;
                break;
            case "spool":
                counts.spoolCount++;
                break;
            case "part":
                counts.partCount++;
                break;
            default:
                log.warn("Unknown item type: {}", item.getType());
        }

        // Recursively count children
        if (item.getChildren() != null) {
            for (HierarchicalItemDto child : item.getChildren()) {
                countItem(child, counts);
            }
        }
    }

    /**
     * Helper class to hold item counts
     */
    private static class ItemCounts {
        long isoCount = 0;
        long spoolCount = 0;
        long partCount = 0;

        long getTotalCount() {
            return isoCount + spoolCount + partCount;
        }
    }
}
