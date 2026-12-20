package com.damdamdeo.pulse.extension.core;

@FunctionalInterface
public interface CheckableProvider<T extends Checkable> {

    T provide();
}
