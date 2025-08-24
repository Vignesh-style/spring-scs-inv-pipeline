package io.github.vignesh.scs.reconciler;

public abstract class DAGNode {

    private final String spec;

    public DAGNode(String spec) {
        this.spec = spec;
    }

    public String getSpec() {
        return spec;
    }
}
