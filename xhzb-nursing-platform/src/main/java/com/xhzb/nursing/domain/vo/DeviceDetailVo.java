package com.xhzb.nursing.domain.vo;

import com.xhzb.nursing.domain.Device;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "设备详情")
public class DeviceDetailVo extends Device {
    @Schema(description = "设备状态")
    private String deviceStatus;

    @Schema(description = "激活时间（北京时间）")
    private LocalDateTime activeTime;

    @Schema(description = "创建人")
    private String creator;
}
