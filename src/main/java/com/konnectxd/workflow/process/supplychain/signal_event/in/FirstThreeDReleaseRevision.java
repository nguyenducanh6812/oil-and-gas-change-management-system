package com.konnectxd.workflow.process.supplychain.signal_event.in;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.ExecutionListener;

@Slf4j
@AllArgsConstructor
public class FirstThreeDReleaseRevision implements ExecutionListener {

    @Override
    public void notify(DelegateExecution delegateExecution) throws Exception {
        log.info("First3DReleaseRevision notified");
        String businessKey = delegateExecution.getVariable("pidNumber").toString();
        delegateExecution.setProcessBusinessKey(businessKey);
    }
}
