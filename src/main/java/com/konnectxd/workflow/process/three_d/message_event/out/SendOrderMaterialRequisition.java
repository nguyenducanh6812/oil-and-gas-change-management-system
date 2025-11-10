package com.konnectxd.workflow.process.three_d.message_event.out;

import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.ProcessEngine;
import org.camunda.bpm.engine.ProcessEngines;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.camunda.bpm.engine.runtime.ProcessInstance;

import java.util.Map;

@Slf4j
public class SendOrderMaterialRequisition implements JavaDelegate {

    @Override
    public void execute(DelegateExecution delegateExecution) throws Exception {
        ProcessEngine processEngine = ProcessEngines.getDefaultProcessEngine();
        RuntimeService runtimeService = processEngine.getRuntimeService();
        Map<String, Object> variables = delegateExecution.getVariables();
        ProcessInstance startedProcessInstance = runtimeService
                .createMessageCorrelation("Message_Order_Material_Requisition")
                .processInstanceBusinessKey(delegateExecution.getBusinessKey())
                .setVariables(variables)
                .correlateStartMessage();
        log.info("Started Supply Chain process instance: {} ", startedProcessInstance.getId());
    }
}
