package com.damdamdeo.pulse.extension.common.runtime.serialization.mixin;

import tools.jackson.databind.module.SimpleModule;

public abstract class MixinAwareModule extends SimpleModule {

    public MixinAwareModule() {
        this(null);
    }

    public MixinAwareModule(final String name) {
        super(name);
        setSerializers(new MixinAwareSerializers());
        setDeserializers(new MixinAwareDeserializers());
    }
}
