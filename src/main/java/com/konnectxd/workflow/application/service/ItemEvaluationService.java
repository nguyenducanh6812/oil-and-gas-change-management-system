package com.konnectxd.workflow.application.service;

import com.konnectxd.workflow.application.dto.SimplifiedItemDto;
import com.konnectxd.workflow.application.dto.response.AffectedEntityDto;
import com.konnectxd.workflow.application.dto.response.ImpactAnalysisResponse;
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
 * Service for evaluating all types of impacted items (spools, parts, isos) using DMN decision tables
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ItemEvaluationService {

    private final DecisionService decisionService;

    /**
     * Evaluates all affected items (spools, parts, isos) and creates simplified DTOs with impact points
     *
     * @param impactAnalysisResponse The response from impact analysis API
     * @return List of simplified item DTOs with impact points
     */
    public List<SimplifiedItemDto> evaluateAllItems(ImpactAnalysisResponse impactAnalysisResponse) {
        List<SimplifiedItemDto> simplifiedItems = new ArrayList<>();

        if (impactAnalysisResponse == null) {
            log.warn("No impact analysis response to evaluate");
            return simplifiedItems;
        }

        // Evaluate spools
        if (impactAnalysisResponse.getAffectedSpools() != null) {
            log.info("Evaluating {} affected spools", impactAnalysisResponse.getAffectedSpools().size());
            simplifiedItems.addAll(evaluateItems(impactAnalysisResponse.getAffectedSpools(), "spool"));
        }

        // Evaluate parts
        if (impactAnalysisResponse.getAffectedParts() != null) {
            log.info("Evaluating {} affected parts", impactAnalysisResponse.getAffectedParts().size());
            simplifiedItems.addAll(evaluateItems(impactAnalysisResponse.getAffectedParts(), "part"));
        }

        // Evaluate isos
        if (impactAnalysisResponse.getAffectedIsos() != null) {
            log.info("Evaluating {} affected isos", impactAnalysisResponse.getAffectedIsos().size());
            simplifiedItems.addAll(evaluateItems(impactAnalysisResponse.getAffectedIsos(), "iso"));
        }

        log.info("Successfully evaluated {} total items with impact points", simplifiedItems.size());
        return simplifiedItems;
    }

    /**
     * Evaluates a list of affected entities of the same type
     *
     * @param entities List of affected entities
     * @param entityType Type of entity ("spool", "part", "iso")
     * @return List of simplified item DTOs
     */
    private List<SimplifiedItemDto> evaluateItems(List<AffectedEntityDto> entities, String entityType) {
        List<SimplifiedItemDto> simplifiedItems = new ArrayList<>();

        for (AffectedEntityDto entity : entities) {
            try {
                SimplifiedItemDto simplifiedItem = evaluateItem(entity, entityType);
                simplifiedItems.add(simplifiedItem);
            } catch (Exception e) {
                log.error("Error evaluating {} {}: {}", entityType, entity.getId(), e.getMessage(), e);
                // Add item with error
                simplifiedItems.add(createErrorItem(entity, entityType, e.getMessage()));
            }
        }

        return simplifiedItems;
    }

    /**
     * Evaluates a single item using DMN decision table
     *
     * @param entity The affected entity to evaluate
     * @param entityType Type of entity ("spool", "part", "iso")
     * @return Simplified item DTO with impact point
     */
    private SimplifiedItemDto evaluateItem(AffectedEntityDto entity, String entityType) {
        Map<String, Object> properties = entity.getProperties();

        if (properties == null) {
            log.warn("{} {} missing properties", entityType, entity.getId());
            return createErrorItem(entity, entityType, "Missing properties");
        }

        // Extract status from properties (can be "latest_status" or "status")
        String status = extractStatus(properties);

        if (status == null) {
            log.warn("{} {} missing status in properties", entityType, entity.getId());
            return createErrorItem(entity, entityType, "Missing status");
        }

        String itemId = entity.getId();
        log.info("Evaluating {}: {} with status: {}", entityType, itemId, status);

        // Prepare decision input for DMN table
        Map<String, Object> decisionInput = new HashMap<>();
        decisionInput.put("itemType", entityType);
        decisionInput.put("latestStatus", status);

        // Evaluate using DMN decision table
        DmnDecisionTableResult result = decisionService.evaluateDecisionTableByKey(
                "Decision_ItemEvaluationTable",
                decisionInput
        );

        // Get impact point from decision result as String
        Object impactPointObj = result.getSingleEntry();
        String impactPoint = impactPointObj != null ? impactPointObj.toString() : "unknown";

        log.info("{} {} assigned impactPoint: {}", entityType, itemId, impactPoint);

        // Extract name/label from properties
        String name = extractName(properties, itemId);

        // Build simplified DTO
        return SimplifiedItemDto.builder()
                .id(itemId)
                .name(name)
                .type(entityType)
                .status(status)
                .impactPoint(impactPoint)
//                .properties(properties)
                .build();
    }

    /**
     * Extracts status from properties map
     * Tries multiple possible field names
     */
    private String extractStatus(Map<String, Object> properties) {
        Object status = properties.get("latest_status");
        if (status == null) {
            status = properties.get("latestStatus");
        }
        if (status == null) {
            status = properties.get("status");
        }
        return status != null ? status.toString() : null;
    }

    /**
     * Extracts name/label from properties map
     */
    private String extractName(Map<String, Object> properties, String defaultName) {
        Object label = properties.get("label");
        if (label == null) {
            label = properties.get("name");
        }
        return label != null ? label.toString() : defaultName;
    }

    /**
     * Creates a simplified item DTO with error information
     *
     * @param entity The affected entity
     * @param entityType Type of entity
     * @param errorMessage The error message
     * @return Simplified item DTO with error
     */
    private SimplifiedItemDto createErrorItem(AffectedEntityDto entity, String entityType, String errorMessage) {
        Map<String, Object> properties = entity.getProperties();
        String status = properties != null ? extractStatus(properties) : "UNKNOWN";
        String name = properties != null ? extractName(properties, entity.getId()) : entity.getId();

        return SimplifiedItemDto.builder()
                .id(entity.getId())
                .name(name)
                .type(entityType)
                .status(status)
                .impactPoint("unknown")
//                .properties(properties)
                .evaluationError(errorMessage)
                .build();
    }
}
