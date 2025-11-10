package com.konnectxd.workflow.process.supplychain.message_event.out;

import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.ProcessEngine;
import org.camunda.bpm.engine.ProcessEngines;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.camunda.bpm.engine.runtime.ProcessInstance;

@Slf4j
public class MaterialAllocatedEvent implements JavaDelegate {
    @Override
    public void execute(DelegateExecution delegateExecution) throws Exception {
        ProcessEngine processEngine = ProcessEngines.getDefaultProcessEngine();
        RuntimeService runtimeService = processEngine.getRuntimeService();
        String businessKey = delegateExecution.getProcessBusinessKey();
        runtimeService.correlateMessage("Message_Material_Allocated", businessKey,delegateExecution.getVariables());
        String orderId = (String) delegateExecution.getVariable("orderId");
        log.info("MaterialAllocatedEvent Triggered: {} ", orderId);
    }
}
