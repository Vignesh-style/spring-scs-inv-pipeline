package io.github.vignesh.scs.controller;

import io.github.vignesh.scs.commons.RECON_MODE;
import io.github.vignesh.scs.config.BuilderConfig;
import io.github.vignesh.scs.config.entities.DataBuilderConfig;
import io.github.vignesh.scs.data.builder.Reconcilable;
import io.github.vignesh.scs.reconciler.MasterReconService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/restservice/scs")
public class SCSController {

    private static final Logger log = LogManager.getLogger(SCSController.class);
    @Autowired
    MasterReconService reconService;

    @Autowired
    BuilderConfig inventoryConfig;

    @Autowired
    ApplicationContext springContext;

    @GetMapping("/")
    String check() {
        return " \n \t _ : : @SCS-BUILDERS : : _   \n \n";
    }


    @PostMapping("/recon")
    public SCSResponse recon(@RequestBody ReconRequestDTO request) {

        try {

            RECON_MODE reconMode = request.getMode();
            List<String> specifications = request.getSpecifications();
            log.info("request received for reconciliation upon specs : {} :: {}", reconMode, specifications);
            reconService.doRecon(reconMode, specifications);

        } catch (Exception e) {
            log.error("Exception while request reconciliation : {}", request, e);
            return new SCSResponse(false, "reconciliation failed check the logs root cause.", e.getCause());
        }

        return new SCSResponse(true, "", "");
    }

    @GetMapping("/active/builders")
    public SCSResponse getActiveBuilders(){

        LocalDateTime now = LocalDateTime.now();
        List<String> reconcilableBuilders = getReconcilableBuilders();

        return new SCSResponse(true, "active-builders-last-updated-" + now, reconcilableBuilders);
    }


    public List<String> getReconcilableBuilders() {

        List<String> reconcilableBuilders = new ArrayList<>();
        Map<String, DataBuilderConfig> builderConfigurations = inventoryConfig.getBuilderConfigurations();

        for (DataBuilderConfig builderSpec : builderConfigurations.values()) {
            Reconcilable bean = springContext.getBean(builderSpec.getBuilderBeanName(), Reconcilable.class);
            if (!bean.isReconciliationStateActive()) reconcilableBuilders.add(builderSpec.getName());
        }
        return reconcilableBuilders;
    }


    /**
     * curl -X POST http://localhost:8080/restservice/scs/recon \
     *   -H "Content-Type: application/json" \
     *   -d '{"mode":"RECON_MODE", "specifications":["item1", "item2", "item3"]}'
     * */

}
