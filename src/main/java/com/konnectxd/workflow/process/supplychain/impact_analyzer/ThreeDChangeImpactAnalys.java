package com.konnectxd.workflow.process.supplychain.impact_analyzer;

import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;

@Slf4j
public class ThreeDChangeImpactAnalys implements JavaDelegate {
    @Override
    public void execute(DelegateExecution delegateExecution) throws Exception {
        String lineNumberChanged = (String) delegateExecution.getVariable("lineNumberChanged");
        String isoNumberChanged = (String) delegateExecution.getVariable("isoNumberChanged");
        log.info("ThreeDChangeImpactAnalys triggered, businessKey-{}, lineNumber-{}, isoNumber-{}",
                delegateExecution.getBusinessKey(), lineNumberChanged, isoNumberChanged);
        //Call Python API to analys impact from 3D change
    }
}
