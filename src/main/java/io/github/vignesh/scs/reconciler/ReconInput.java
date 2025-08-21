package io.github.vignesh.scs.reconciler;

public class ReconInput {

    private boolean isRetriggerfailedObjects;

    public ReconInput(boolean isRetriggerfailedObjects) {
        this.isRetriggerfailedObjects = isRetriggerfailedObjects;
    }

    public boolean isRetriggerfailedObjects()
    {
        return isRetriggerfailedObjects;
    }
}
