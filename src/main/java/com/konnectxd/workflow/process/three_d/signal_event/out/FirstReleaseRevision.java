package com.konnectxd.workflow.process.three_d.signal_event.out;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.ExecutionListener;

@Slf4j
@AllArgsConstructor
public class FirstReleaseRevision implements ExecutionListener {

    @Override
    public void notify(DelegateExecution delegateExecution) throws Exception {
        log.info("FirstReleaseRevision notified");
        String businessKey = delegateExecution.getVariable("pidNumber").toString();
        delegateExecution.setProcessBusinessKey(businessKey);
    }
}
