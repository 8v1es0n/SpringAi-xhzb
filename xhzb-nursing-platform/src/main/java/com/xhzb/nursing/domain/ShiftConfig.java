package com.xhzb.nursing.domain;

import java.time.LocalTime;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.xhzb.common.annotation.Excel;
import com.xhzb.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "班次配置实体")
public class ShiftConfig extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Integer shiftId;

    @Excel(name = "班次名称")
    private String shiftName;

    @Excel(name = "开始时间")
    private LocalTime startTime;

    @Excel(name = "结束时间")
    private LocalTime endTime;

    @Excel(name = "是否跨天", readConverterExp = "0=否,1=是")
    private Integer isNextDay;

    private Integer sortOrder;

    public Integer getShiftId() { return shiftId; }
    public void setShiftId(Integer shiftId) { this.shiftId = shiftId; }
    public String getShiftName() { return shiftName; }
    public void setShiftName(String shiftName) { this.shiftName = shiftName; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    public Integer getIsNextDay() { return isNextDay; }
    public void setIsNextDay(Integer isNextDay) { this.isNextDay = isNextDay; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("shiftId", getShiftId())
            .append("shiftName", getShiftName())
            .append("startTime", getStartTime())
            .append("endTime", getEndTime())
            .append("isNextDay", getIsNextDay())
            .append("sortOrder", getSortOrder())
            .append("remark", getRemark())
            .toString();
    }
}