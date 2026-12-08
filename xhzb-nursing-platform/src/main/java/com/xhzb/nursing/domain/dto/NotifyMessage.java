package com.xhzb.nursing.domain.dto;

import java.io.Serializable;
import lombok.Data;

@Data
public class NotifyMessage implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer notifyType;
    private Boolean isAllConsumer;
    private Integer physicalLocationType;
    private String accessLocation;
    private String productName;
    private String functionName;
    private String dataValue;
    private String deviceDescription;
}
