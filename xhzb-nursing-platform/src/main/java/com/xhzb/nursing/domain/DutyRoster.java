package com.xhzb.nursing.domain;

import java.time.LocalDate;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.xhzb.common.annotation.Excel;
import com.xhzb.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "值班排班实体")
public class DutyRoster extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long rosterId;

    @Excel(name = "护理员ID")
    private Long userId;

    @Excel(name = "班次ID")
    private Integer shiftId;

    @Excel(name = "值班日期")
    private LocalDate dutyDate;

    @Excel(name = "状态", readConverterExp = "0=正常,1=调休,2=请假")
    private String status;

    private transient String shiftName;
    private transient String userName;

    public Long getRosterId() { return rosterId; }
    public void setRosterId(Long rosterId) { this.rosterId = rosterId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Integer getShiftId() { return shiftId; }
    public void setShiftId(Integer shiftId) { this.shiftId = shiftId; }
    public LocalDate getDutyDate() { return dutyDate; }
    public void setDutyDate(LocalDate dutyDate) { this.dutyDate = dutyDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getShiftName() { return shiftName; }
    public void setShiftName(String shiftName) { this.shiftName = shiftName; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("rosterId", getRosterId())
            .append("userId", getUserId())
            .append("shiftId", getShiftId())
            .append("dutyDate", getDutyDate())
            .append("status", getStatus())
            .append("remark", getRemark())
            .toString();
    }
}