package com.damdamdeo.pulse.extension.query.deployment.file.filigrane;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class FiligraneTestSpy {

    private final List<String> called = new ArrayList<>();

    public void add(String value) {
        called.add(value);
    }

    public List<String> getCalled() {
        return called;
    }

    public void reset() {
        called.clear();
    }
}
