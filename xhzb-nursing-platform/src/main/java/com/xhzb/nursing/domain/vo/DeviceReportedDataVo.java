package com.xhzb.nursing.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "设备上报属性")
public class DeviceReportedDataVo {
    @Schema(description = "功能标识")
    private String functionId;

    @Schema(description = "上报时间（北京时间）")
    private LocalDateTime eventTime;

    @Schema(description = "上报值")
    private Object value;
}
