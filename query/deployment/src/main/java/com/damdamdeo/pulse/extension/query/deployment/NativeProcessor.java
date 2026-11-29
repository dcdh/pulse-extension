package com.damdamdeo.pulse.extension.query.deployment;

import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.nativeimage.ReflectiveClassBuildItem;

public class NativeProcessor {

    @BuildStep
    ReflectiveClassBuildItem registerCaffeineClassesForReflection() {
        return ReflectiveClassBuildItem.builder("com.github.benmanes.caffeine.cache.SSLMSW")
                .constructors().fields().methods().build();
    }
}
/*
cuisine-production       | 2026-11-29 11:04:02,000 ERROR [io.quarkus.scheduler.common.runtime.StatusEmitterInvoker] (executor-thread-2) Error occurred while executing task for trigger IntervalTrigger [id=1_com.damdamdeo.pulse.extension.query.runtime.file.FileCacheCleaner#cleanUp, interval=300000]: java.util.concurrent.CompletionException: java.lang.IllegalStateException: SSLMSW
cuisine-production       |      at java.base@25.0.5.1/java.util.concurrent.CompletableFuture.wrapInCompletionException(CompletableFuture.java:323)
cuisine-production       |      at java.base@25.0.5.1/java.util.concurrent.CompletableFuture.encodeThrowable(CompletableFuture.java:376)
cuisine-production       |      at java.base@25.0.5.1/java.util.concurrent.CompletableFuture.completeThrowable(CompletableFuture.java:391)
cuisine-production       |      at java.base@25.0.5.1/java.util.concurrent.CompletableFuture.uniWhenComplete(CompletableFuture.java:895)
cuisine-production       |      at java.base@25.0.5.1/java.util.concurrent.CompletableFuture.uniWhenCompleteStage(CompletableFuture.java:908)
cuisine-production       |      at java.base@25.0.5.1/java.util.concurrent.CompletableFuture.whenComplete(CompletableFuture.java:2384)
cuisine-production       |      at java.base@25.0.5.1/java.util.concurrent.CompletableFuture$MinimalStage.whenComplete(CompletableFuture.java:2967)
cuisine-production       |      at io.quarkus.scheduler.common.runtime.DefaultInvoker.invoke(DefaultInvoker.java:25)
cuisine-production       |      at io.quarkus.scheduler.common.runtime.DelegateInvoker.invokeDelegate(DelegateInvoker.java:29)
cuisine-production       |      at io.quarkus.scheduler.common.runtime.StatusEmitterInvoker.invoke(StatusEmitterInvoker.java:35)
cuisine-production       |      at io.quarkus.scheduler.common.runtime.DelegateInvoker.invokeDelegate(DelegateInvoker.java:29)
cuisine-production       |      at io.quarkus.scheduler.common.runtime.SkipConcurrentExecutionInvoker.invoke(SkipConcurrentExecutionInvoker.java:37)
cuisine-production       |      at io.quarkus.scheduler.common.runtime.DelegateInvoker.invokeDelegate(DelegateInvoker.java:29)
cuisine-production       |      at io.quarkus.scheduler.common.runtime.DelegateInvoker.invokeComplete(DelegateInvoker.java:36)
cuisine-production       |      at io.quarkus.scheduler.common.runtime.OffloadingInvoker$2.call(OffloadingInvoker.java:54)
cuisine-production       |      at io.quarkus.scheduler.common.runtime.OffloadingInvoker$2.call(OffloadingInvoker.java:51)
cuisine-production       |      at io.vertx.core.impl.ContextImpl.lambda$executeBlocking$4(ContextImpl.java:192)
cuisine-production       |      at io.vertx.core.impl.ContextInternal.dispatch(ContextInternal.java:270)
cuisine-production       |      at io.vertx.core.impl.ContextImpl$1.execute(ContextImpl.java:221)
cuisine-production       |      at io.vertx.core.impl.WorkerTask.run(WorkerTask.java:56)
cuisine-production       |      at io.quarkus.vertx.core.runtime.VertxCoreRecorder$15.runWith(VertxCoreRecorder.java:682)
cuisine-production       |      at org.jboss.threads.EnhancedQueueExecutor$Task.doRunWith(EnhancedQueueExecutor.java:2651)
cuisine-production       |      at org.jboss.threads.EnhancedQueueExecutor$Task.run(EnhancedQueueExecutor.java:2630)
cuisine-production       |      at org.jboss.threads.EnhancedQueueExecutor.runThreadBody(EnhancedQueueExecutor.java:1622)
cuisine-production       |      at org.jboss.threads.EnhancedQueueExecutor$ThreadBody.run(EnhancedQueueExecutor.java:1589)
cuisine-production       |      at org.jboss.threads.DelegatingRunnable.run(DelegatingRunnable.java:11)
cuisine-production       |      at org.jboss.threads.ThreadLocalResettingRunnable.run(ThreadLocalResettingRunnable.java:11)
cuisine-production       |      at io.netty.util.concurrent.FastThreadLocalRunnable.run(FastThreadLocalRunnable.java:30)
cuisine-production       |      at java.base@25.0.5.1/java.lang.Thread.runWith(Thread.java:1487)
cuisine-production       |      at java.base@25.0.5.1/java.lang.Thread.run(Thread.java:1474)
cuisine-production       |      at org.graalvm.nativeimage.builder/com.oracle.svm.core.thread.PlatformThreads.threadStartRoutine(PlatformThreads.java:832)
cuisine-production       |      at org.graalvm.nativeimage.builder/com.oracle.svm.core.thread.PlatformThreads.threadStartRoutine(PlatformThreads.java:808)
cuisine-production       | Caused by: java.lang.IllegalStateException: SSLMSW
cuisine-production       |      at com.github.benmanes.caffeine.cache.LocalCacheFactory.newFactory(LocalCacheFactory.java:122)
cuisine-production       |      at java.base@25.0.5.1/java.util.concurrent.ConcurrentHashMap.computeIfAbsent(ConcurrentHashMap.java:1724)
cuisine-production       |      at com.github.benmanes.caffeine.cache.LocalCacheFactory.loadFactory(LocalCacheFactory.java:105)
cuisine-production       |      at com.github.benmanes.caffeine.cache.LocalCacheFactory.newBoundedLocalCache(LocalCacheFactory.java:54)
cuisine-production       |      at com.github.benmanes.caffeine.cache.BoundedLocalCache$BoundedLocalManualCache.<init>(BoundedLocalCache.java:3987)
cuisine-production       |      at com.github.benmanes.caffeine.cache.BoundedLocalCache$BoundedLocalManualCache.<init>(BoundedLocalCache.java:3983)
cuisine-production       |      at com.github.benmanes.caffeine.cache.Caffeine.build(Caffeine.java:1085)
cuisine-production       |      at com.damdamdeo.pulse.extension.query.runtime.file.FileCacheProducer.cache(FileCacheProducer.java:42)
cuisine-production       |      at com.damdamdeo.pulse.extension.query.runtime.file.FileCacheProducer_ProducerMethod_cache_Vcwjw2QlZnuVEcFCkdMLcNbPtxs_Bean.create(Unknown Source)
cuisine-production       |      at com.damdamdeo.pulse.extension.query.runtime.file.FileCacheProducer_ProducerMethod_cache_Vcwjw2QlZnuVEcFCkdMLcNbPtxs_Bean.create(Unknown Source)
cuisine-production       |      at io.quarkus.arc.impl.AbstractSharedContext.createInstanceHandle(AbstractSharedContext.java:119)
cuisine-production       |      at io.quarkus.arc.impl.AbstractSharedContext$1.get(AbstractSharedContext.java:38)
cuisine-production       |      at io.quarkus.arc.impl.AbstractSharedContext$1.get(AbstractSharedContext.java:35)
cuisine-production       |      at io.quarkus.arc.generator.Default_jakarta_enterprise_context_ApplicationScoped_ContextInstances.ch147(Unknown Source)
cuisine-production       |      at io.quarkus.arc.generator.Default_jakarta_enterprise_context_ApplicationScoped_ContextInstances.computeIfAbsent(Unknown Source)
cuisine-production       |      at io.quarkus.arc.impl.AbstractSharedContext.get(AbstractSharedContext.java:35)
cuisine-production       |      at io.quarkus.arc.impl.ClientProxies.getApplicationScopedDelegate(ClientProxies.java:23)
cuisine-production       |      at com.github.benmanes.caffeine.cache.FileCacheProducer_ProducerMethod_cache_Vcwjw2QlZnuVEcFCkdMLcNbPtxs_ClientProxy.arc$delegate(Unknown Source)
cuisine-production       |      at com.github.benmanes.caffeine.cache.FileCacheProducer_ProducerMethod_cache_Vcwjw2QlZnuVEcFCkdMLcNbPtxs_ClientProxy.cleanUp(Unknown Source)
cuisine-production       |      at com.damdamdeo.pulse.extension.query.runtime.file.FileCacheCleaner.cleanUp(FileCacheCleaner.java:58)
cuisine-production       |      at com.damdamdeo.pulse.extension.query.runtime.file.FileCacheCleaner_ClientProxy.cleanUp(Unknown Source)
cuisine-production       |      at com.damdamdeo.pulse.extension.query.runtime.file.FileCacheCleaner_ScheduledInvoker_cleanUp_e765ce313558110fe38e66f1d9ce2844d6c8847e.invokeBean(Unknown Source)
cuisine-production       |      ... 25 more
cuisine-production       | Caused by: java.lang.ClassNotFoundException: com.github.benmanes.caffeine.cache.SSLMSW
cuisine-production       |      at org.graalvm.nativeimage.builder/com.oracle.svm.core.hub.ClassForNameSupport.forName(ClassForNameSupport.java:327)
cuisine-production       |      at org.graalvm.nativeimage.builder/com.oracle.svm.core.hub.ClassForNameSupport.forName(ClassForNameSupport.java:297)
 */
