package com.konnectxd.workflow.process.three_d.impact_analyzer;

import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;

@Slf4j
public class PIDChangeImpactAnalys implements JavaDelegate {
    @Override
    public void execute(DelegateExecution delegateExecution) throws Exception {
      log.info("PIDChangeImpactAnalys triggered, businessKey: {}", delegateExecution.getBusinessKey());
    }
}
