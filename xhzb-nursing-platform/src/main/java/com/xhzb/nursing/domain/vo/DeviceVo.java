package com.xhzb.nursing.domain.vo;


import com.xhzb.nursing.domain.DeviceData;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 房间/床位绑定的设备VO
 *
 * @author ruoyi
 */
@Data
@Schema(description = "设备VO")
public class DeviceVo {

    @Schema(title = "设备ID")
    private Long id;

    @Schema(title = "物联网设备ID")
    private String iotId;

    @Schema(title = "设备名称")
    private String deviceName;

    @Schema(title = "产品key")
    private String productKey;

    @Schema(title = "产品名称")
    private String productName;

    @Schema(title = "设备上报的最新数据")
    private List<DeviceData> deviceDataVos;
}

