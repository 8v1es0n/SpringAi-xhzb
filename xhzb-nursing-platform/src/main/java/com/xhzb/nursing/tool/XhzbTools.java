package com.xhzb.nursing.tool;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xhzb.nursing.domain.NursingProject;
import com.xhzb.nursing.service.INursingProjectService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 *     spring ai 调用的 function  call   tool工具
 */

@Component
public class XhzbTools {
    @Autowired
    private INursingProjectService nursingProjectService;

    //  定义一个 工具方法 调用护理项目信息
    @Tool(description = "获取护理项目全部信息")
    public List<NursingProject> getNursingProjectInfo() {
        // 获取护理项目信息
        List<NursingProject> nursingProjects = nursingProjectService.list();
        return nursingProjects;
    }

    @Tool(description = "根据价格查询获取护理项目信息")
    public List<NursingProject> getNursingProjectInfoByPrice(@ToolParam(description = "查询低于用户提问价格的护理项目信息") Double price) {
        // 获取护理项目信息   eq   le   ne
        LambdaQueryWrapper<NursingProject> nplqw = new LambdaQueryWrapper<NursingProject>();
        nplqw = nplqw.le(NursingProject::getPrice, price);
        return nursingProjectService.list(nplqw);
    }
}
