package io.github.vignesh.scs.config.entities;

public class ReconcilerConfig {

    private String BeanName;
    private String isReconEnabled;
    private String retriggerFailedObjects;

    public String getBeanName() {
        return BeanName;
    }

    public void setBeanName(String BeanName) {
        this.BeanName = BeanName;
    }

    public String getIsReconEnabled() {
        return isReconEnabled;
    }

    public boolean isReconEnabled(){
        return isReconEnabled.equalsIgnoreCase("true");
    }

    public void setIsReconEnabled(String isReconEnabled) {
        this.isReconEnabled = isReconEnabled;
    }

    public String getRetriggerFailedObjects() {
        return retriggerFailedObjects;
    }

    public boolean isRetriggerFailedObjectEnabled(){
        return getRetriggerFailedObjects().equalsIgnoreCase("true");
    }

    public void setRetriggerFailedObjects(String retriggerFailedObjects) {
        this.retriggerFailedObjects = retriggerFailedObjects;
    }

    @Override
    public String toString() {
        return "ReconcilerConfig{" +
                "BeanName='" + BeanName + '\'' +
                ", isReconEnabled=" + isReconEnabled +
                ", retriggerFailedObjects=" + retriggerFailedObjects +
                '}';
    }
}
