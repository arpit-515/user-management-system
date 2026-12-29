package com.company.usercreation.dto;

import com.company.usercreation.model.DcPin;
import java.util.ArrayList;
import java.util.List;

public class PinListWrapper {
    private List<DcPin> pins = new ArrayList<>();

    public PinListWrapper() {
    }

    public List<DcPin> getPins() {
        return pins;
    }

    public void setPins(List<DcPin> pins) {
        this.pins = pins;
    }
}
