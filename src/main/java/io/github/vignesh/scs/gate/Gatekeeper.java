package io.github.vignesh.scs.gate;

import io.github.vignesh.scs.commons.DataBuilderStreamObject;
import io.github.vignesh.scs.commons.StreamObject;
import io.github.vignesh.scs.data.builder.Reconcilable;
import jakarta.annotation.PostConstruct;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.*;
import java.util.function.Consumer;

@Component
public class Gatekeeper {

    private static final Logger log = LogManager.getLogger(Gatekeeper.class);

    @Autowired
    private ApplicationContext springContext;

    private final StreamBridge streamBridge;

    private final Map<String, ConcurrentLinkedQueue<StreamObject>> builderBufferMap = new ConcurrentHashMap<>();

    public Gatekeeper(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    @PostConstruct
    public void initFlushExecutor() {
        ScheduledExecutorService flushExecutor = Executors.newScheduledThreadPool(1);
        flushExecutor.scheduleAtFixedRate(this::flushBufferedEvents, 30, 30, TimeUnit.SECONDS);
    }

    @Bean
    public Consumer<StreamObject> gatekeeperIn0() {
        return msg -> {

            log.info("Received from RECON: {}", msg);

            if (msg instanceof DataBuilderStreamObject streamPayLoad) {

                String builderBeanName = streamPayLoad.builderInformation.getBuilderBeanName();
                Reconcilable builder = springContext.getBean(builderBeanName, Reconcilable.class);

                if (!builder.isReconciliationStateActive())
                    log.info("Reconciliation not running for builder: {}", builderBeanName);

                log.info("streamBridge send {}", streamPayLoad);

                boolean send = streamBridge.send("gatekeeper-out-0", MessageBuilder.withPayload(streamPayLoad)
                        .build());

                log.info("streamBridge recon send result : {}", send);
            }
        };
    }

    @Bean
    public Consumer<StreamObject> gatekeeperIn1() {
        return msg -> {

            log.info("Received from ONLINE: {}", msg);

            DataBuilderStreamObject streamPayload = (DataBuilderStreamObject) msg;
            String builderBeanName = streamPayload.builderInformation.getBuilderBeanName();
            Reconcilable builder = springContext.getBean(builderBeanName, Reconcilable.class);

            if (builder.isReconciliationStateActive()) {
                // Buffer event
                builderBufferMap.computeIfAbsent(builderBeanName, b -> new ConcurrentLinkedQueue<>()).add(streamPayload);
                log.info("Buffered online event for builder {} due to active reconciliation", builderBeanName);
                return;
            }

            boolean send = streamBridge.send("gatekeeper-out-0", msg);

            log.info("streamBridge online send result : {}", send);
        };
    }

    private void flushBufferedEvents() {

        builderBufferMap.forEach((builderBeanName, queue) -> {

            Reconcilable builder = springContext.getBean(builderBeanName, Reconcilable.class);

            if (!builder.isReconciliationStateActive() && !queue.isEmpty()) {
                log.info("Flushing {} buffered events for builder {}", queue.size(), builderBeanName);

                StreamObject event;
                while ((event = queue.poll()) != null) {
                    streamBridge.send("gatekeeper-out-0", event);
                }
            }
            else if (!queue.isEmpty()){
                log.info("reconciliation is active for the builder : {} with activeOnlineQ - sizing : {}", builderBeanName, queue.size());
            }
        });
    }
}

/**
 * Functional Binding.
 * */

//@Autowired
//private ApplicationContext applicationContext;
//
//private final Map<String, ConcurrentLinkedQueue<StreamObject>> builderBufferMap = new ConcurrentHashMap<>();
//
//@PostConstruct
//public void initFlushExecutor() {
//    log.info("starting ----> {}", "initFlushExecutor");
//    ScheduledExecutorService flushExecutor = Executors.newScheduledThreadPool(1);
//    flushExecutor.scheduleAtFixedRate(this::flushBufferedEvents, 30, 10, TimeUnit.SECONDS);
//}
//
//
//@Bean
//public Function<StreamObject, StreamObject> gatekeeperIn0() {
//    return msg -> {
//        log.info("Received from RECON: {}", msg);
//
//        if (msg instanceof DataBuilderQueueObject) {
//            DataBuilderQueueObject streamPayload = (DataBuilderQueueObject) msg;
//
//            String builderBeanName = streamPayload.builderInformation.getBuilderBeanName();
//            Reconcilable builder = applicationContext.getBean(builderBeanName, Reconcilable.class);
//
//            if (!builder.isReconciliationStateActive()) {
//                log.error("Reconciliation not running for builder: {}", builderBeanName);
//                return null;
//            }
//
//            log.info("Forwarding to builder-events: {}", streamPayload);
//
//            // Once reconciliation completes, deactivate
//            builder.deactivateReconciliation();
//
//            return streamPayload;
//        }
//        return null;
//    };
//}
//
//@Bean
//public Function<StreamObject, StreamObject> gatekeeperIn1() {
//    return msg -> {
//        log.info("Received from ONLINE: {}", msg);
//
//        if (!(msg instanceof DataBuilderQueueObject)) {
//            return null;
//        }
//
//        DataBuilderQueueObject streamPayload = (DataBuilderQueueObject) msg;
//        String builderBeanName = streamPayload.builderInformation.getBuilderBeanName();
//        Reconcilable builder = applicationContext.getBean(builderBeanName, Reconcilable.class);
//
//        if (builder.isReconciliationStateActive()) {
//            // Buffer event
//            builderBufferMap.computeIfAbsent(builderBeanName, b -> new ConcurrentLinkedQueue<>()).add(streamPayload);
//            log.info("Buffered online event for builder {} due to active reconciliation", builderBeanName);
//            return null;
//        }
//
//        return streamPayload;
//    };
//}
//
//private void flushBufferedEvents() {
//    builderBufferMap.forEach((builderBeanName, queue) -> {
//        Reconcilable builder = applicationContext.getBean(builderBeanName, Reconcilable.class);
//
//        if (!builder.isReconciliationStateActive() && !queue.isEmpty()) {
//            log.info("Flushing {} buffered events for builder {}", queue.size(), builderBeanName);
//
//            StreamObject event;
//            while ((event = queue.poll()) != null) {
//                // Manually send since flush happens outside Function binding
//                // You can inject a Supplier<List<StreamObject>> if you want full stream compliance.
//                applicationContext.getBean(SinkBridgeHelper.class).sendToBuilder(event);
//            }
//        }
//    });
//}
//
//@Component
//public static class SinkBridgeHelper {
//    @Autowired
//    private StreamBridge streamBridge;
//
//    public void sendToBuilder(StreamObject obj) {
//        streamBridge.send("gatekeeperIn0-out-0", MessageBuilder.withPayload(obj).build());
//    }
//}
