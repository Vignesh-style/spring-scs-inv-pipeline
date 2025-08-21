package io.github.vignesh.scs.config.entities;

public class ListenerConfig {

    private String BeanName;

    public String getBeanName() {
        return BeanName;
    }

    public void setBeanName(String BeanName) {
        this.BeanName = BeanName;
    }

    @Override
    public String toString() {
        return "ListenerConfig{" +
                "BeanName='" + BeanName + '\'' +
                '}';
    }
}
