package io.github.vignesh.scs.controller;

import io.github.vignesh.scs.commons.RECON_MODE;

import java.util.List;

public class ReconRequestDTO {

    private RECON_MODE mode;
    private List<String> specifications;

    public RECON_MODE getMode() {
        return mode;
    }

    public void setMode(RECON_MODE mode) {
        this.mode = mode;
    }

    public List<String> getSpecifications() {
        return specifications;
    }

    public void setSpecifications(List<String> specifications) {
        this.specifications = specifications;
    }

}


