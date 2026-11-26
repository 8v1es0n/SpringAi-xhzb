package com.xhzb.nursing.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 当前在岗值班人员DTO
 */
@Data
@Schema(description = "当前在岗值班人员")
public class CurrentDutyUserDTO {

    /** 排班ID */
    @Schema(title = "排班ID")
    private Long rosterId;

    /** 护理员用户ID */
    @Schema(title = "护理员用户ID")
    private Long userId;

    /** 护理员姓名 */
    @Schema(title = "护理员姓名")
    private String userName;

    /** 班次ID */
    @Schema(title = "班次ID")
    private Integer shiftId;

    /** 班次名称 */
    @Schema(title = "班次名称")
    private String shiftName;

    /** 值班日期 */
    @Schema(title = "值班日期")
    private String dutyDate;

    /** 状态（0正常 1调休 2请假） */
    @Schema(title = "状态")
    private String status;
}
