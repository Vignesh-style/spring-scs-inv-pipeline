package io.github.vignesh.scs.reconciler;

import io.github.vignesh.scs.commons.RECON_MODE;
import io.github.vignesh.scs.config.BuilderConfig;
import io.github.vignesh.scs.data.builder.Reconcilable;
import io.github.vignesh.scs.config.entities.DataBuilderConfig;
import io.github.vignesh.scs.config.entities.ReconcilerConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Service
public class MasterReconService {

    @Autowired
    BuilderConfig BuilderConfig;

    @Autowired
    ApplicationContext springContext;

    @Autowired
    SequentialReconciliationTask sequentialReconciliationTask;

    @Autowired
    DAGReconciliationExecutor DAGExecutor;

    private static final Logger log = LogManager.getLogger(MasterReconService.class);
    private final StreamBridge streamBridge;

    public MasterReconService(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    public void doRecon(RECON_MODE reconMode, List<String> specifications) {

        log.info("reconMode : {} & specifications : {}", reconMode, specifications);

        if (RECON_MODE.FULL_RECON.equals(reconMode)) {
            doFullRecon();
        } else if (RECON_MODE.SPEC_RECON.equals(reconMode)){
            proceedReconciliation(specifications);
        }
    }

    private void doFullRecon() {

        Map<String, List<ReconcilerConfig>> builderToReconcilerConfigs = BuilderConfig.getBuilderToReconcilerConf();

        builderToReconcilerConfigs.forEach((key, value)
                -> log.info("doFullRecon --> launching builders :: {} & its Reconcilers : {}", key, value));

        proceedReconciliation(builderToReconcilerConfigs.keySet());
    }

    private void proceedReconciliation(Collection<String> reconSpecifications) {

        Map<String, DataBuilderConfig> dataBuilderConfig = BuilderConfig.getBuilderConfigurations();
        Reconcilable builder = null;

        for (String spec : reconSpecifications) {

            try {

                DataBuilderConfig config = dataBuilderConfig.get(spec);
                if (config == null) continue;

                builder = springContext.getBean(config.getBuilderBeanName(), Reconcilable.class);

                if (builder.isReconciliationStateActive()){
                    log.info("Already Recon is Active for the : {}, Hence not proceeding for this builder", spec);
                    continue;
                }

                builder.activeReconciliation();
                List<String> parents = config.getParentBuilders();

                log.info("activating reconciliation for spec : {} & task submission on DAG with parents : {}", spec, parents);
                DAGExecutor.submitSpec(spec, parents, sequentialReconciliationTask);

            } catch (Exception e) {
                log.error("Exception while proceedReconciliation -- submission for --> spec : {}", spec, e);
                if (builder != null) builder.deactivateReconciliation();
            }
        }

        log.info("runReconciliation -- submitted for --> reconSpecification : {}", reconSpecifications);
    }

}
