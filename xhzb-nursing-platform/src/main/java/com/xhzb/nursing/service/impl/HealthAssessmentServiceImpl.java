package com.xhzb.nursing.service.impl;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xhzb.common.exception.base.BaseException;
import com.xhzb.common.utils.DateUtils;
import com.xhzb.common.utils.PDFUtil;
import com.xhzb.common.utils.SecurityUtils;
import com.xhzb.nursing.domain.HealthAssessmentDataCollection;
import com.xhzb.nursing.domain.HealthAssessmentReport;
import com.xhzb.nursing.domain.dto.health.BasicInfo;
import com.xhzb.nursing.domain.dto.health.ElderAssessmentDto;
import com.xhzb.nursing.domain.dto.health.HealthAssessmentDto;
import com.xhzb.nursing.mapper.HealthAssessmentReportMapper;
import com.xhzb.nursing.service.IHealthAssessmentDataCollectionService;
import com.xhzb.nursing.service.IHealthAssessmentReportService;
import com.xhzb.nursing.util.JSONFormatUtils;
import com.xhzb.oss.client.OSSAliyunFileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.xhzb.nursing.mapper.HealthAssessmentMapper;
import com.xhzb.nursing.domain.HealthAssessment;
import com.xhzb.nursing.service.IHealthAssessmentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Map;

/**
 * 健康评估记录Service业务层处理
 *
 * @author ruoyi
 * @date 2026-12-01
 */
@Service
@Slf4j
public class HealthAssessmentServiceImpl extends ServiceImpl<HealthAssessmentMapper, HealthAssessment> implements IHealthAssessmentService {
    @Autowired
    private HealthAssessmentMapper healthAssessmentMapper;
    @Autowired
    private IHealthAssessmentReportService healthAssessmentReportService;
    @Autowired
    private IHealthAssessmentDataCollectionService healthAssessmentDataCollectionService;

    /**
     * 查询健康评估记录
     *
     * @param id 健康评估记录主键
     * @return 健康评估记录
     */
    @Override
    public HealthAssessment selectHealthAssessmentById(Long id) {
        return getById(id);
    }

    /**
     * 查询健康评估记录列表
     *
     * @param healthAssessment 健康评估记录
     * @return 健康评估记录
     */
    @Override
    public List<HealthAssessment> selectHealthAssessmentList(HealthAssessment healthAssessment) {
        return healthAssessmentMapper.selectHealthAssessmentList(healthAssessment);
    }

    /**
     * 新增健康评估记录
     * @param dto 健康评估记录
     * @return 结果
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long insertHealthAssessment(ElderAssessmentDto dto)
    {
        return saveOrUpdateHealthAssessment(dto);
    }

    /**
     * 新增或修改健康评估记录
     * @param dto
     * @return
     */
    private Long saveOrUpdateHealthAssessment(ElderAssessmentDto dto) {
        // 保存两份数据，评估基本信息表，评估详细数据表  注意，这两个表的主键是一样的
        HealthAssessment healthAssessment = new HealthAssessment();
        // 如果id不为空，则根据id查询评估基本信息
        if(dto.getId() != null){
            //查询状态  如果是评估完成，则不能再新增或修改
            HealthAssessment ha = getById(dto.getId());
            if(!ha.getEvaluationProgress().equals(0)){
                throw new BaseException("评估已完成，不能再次修改");
            }
            healthAssessment = ha;
        }else {
            // 入住状态  默认为0  未入住
            healthAssessment.setCheckInStatus(0);
            // 核心建议  默认为null
            healthAssessment.setCoreSuggestion(null);
            // 评估进度  默认为0  评估中
            healthAssessment.setEvaluationProgress(0);
        }
        // 老人姓名  从基本信息中获取
        healthAssessment.setElderName(dto.getBasicInfo().getElderName());
        // 身份证号码  从基本信息中获取
        healthAssessment.setIdCard(dto.getBasicInfo().getIdCard());
        // 保存，会自动主键返回
        saveOrUpdate(healthAssessment);

        //评估数据数据采集表
        HealthAssessmentDataCollection healthAssessmentDataCollection = new HealthAssessmentDataCollection();
        // 设置主键，与评估基本信息表的主键一致
        healthAssessmentDataCollection.setId(healthAssessment.getId());
        // 其余字段主要是为了方便展示使用，全部转换为JSON字符串中，存储到字段中
        // 基本信息
        healthAssessmentDataCollection.setBasicInfo(JSONUtil.toJsonStr(dto.getBasicInfo()));
        // 健康评估
        healthAssessmentDataCollection.setHealthAssessment(JSONUtil.toJsonStr(dto.getHealthAssessmentDto()));
        // 日常生活活动
        healthAssessmentDataCollection.setDailyLivingActivities(JSONUtil.toJsonStr(dto.getDailyLivingActivities()));
        // 精神状态
        healthAssessmentDataCollection.setMentalState(JSONUtil.toJsonStr(dto.getMentalState()));
        // 感知与沟通
        healthAssessmentDataCollection.setPerceptionCommunication(JSONUtil.toJsonStr(dto.getPerceptionAndCommunication()));
        // 社会参与
        healthAssessmentDataCollection.setSocialParticipation(JSONUtil.toJsonStr(dto.getSocialParticipation()));

        healthAssessmentDataCollectionService.saveOrUpdate(healthAssessmentDataCollection);

        //返回主键，方便前端查询或处理
        return healthAssessment.getId();
    }

    /**
     * 修改健康评估记录
     *
     * @param dto 健康评估记录
     * @return 结果
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long updateHealthAssessment(ElderAssessmentDto dto)
    {
        return saveOrUpdateHealthAssessment(dto);
    }

    /**
     * 批量删除健康评估记录
     *
     * @param ids 需要删除的健康评估记录主键
     * @return 结果
     */
    @Override
    public int deleteHealthAssessmentByIds(Long[] ids) {
        return removeByIds(Arrays.asList(ids)) ? 1 : 0;
    }

    /**
     * 删除健康评估记录信息
     *
     * @param id 健康评估记录主键
     * @return 结果
     */
    @Override
    public int deleteHealthAssessmentById(Long id) {
        return removeById(id) ? 1 : 0;
    }


    @Autowired
    private OSSAliyunFileStorageService fileStorageService;
    @Autowired
    private ChatClient aiReportChatClient;


    @Override
    public Long assessmentData(ElderAssessmentDto elderAssessmentDto) {
        Long assessmentId = elderAssessmentDto.getId();
        //  2  先做能力评估 ---能力评估数据 : 准备报告实体类对象
        HealthAssessmentReport healthAssessmentReport = new HealthAssessmentReport();
        healthAssessmentReport.setHealthAssessmentId(assessmentId);
        healthAssessmentReport.setAssessmentTime(LocalDateTime.now());
        healthAssessmentReport.setAssessorName(SecurityUtils.getLoginUser().getUsername());
        healthAssessmentReport.setCheckInStatus(0);// 未入住

        log.info("==============开始老人能力评估：第二部分数据==========================");
        //  生成能力评估提示词
        String twoPrompt = getTwoPrompt(elderAssessmentDto, healthAssessmentReport);
        //  调用AI能力评估接口，获取JSON字符串数据
        String jsonTowString = aiReportChatClient.prompt().user(twoPrompt).call().content();
        //  清洗大模型响应数据(去除非不要字符)
        String jsonString = JSONFormatUtils.stripMarkdownCodeFence(jsonTowString);
        //   jsonTwoString  {key:Value}----json字符串 数据  解析 注入healthAssessmentReport   {}     []
        JSONObject jsonTwoObject = JSONUtil.parseObj(jsonString);
        setAssessmentData(healthAssessmentReport,jsonTwoObject);// 评估报告的json数据 注入到healthAssessmentReport中
        //  3. 体检报告 保存  第三部分
        log.info("==============开始老人健康体检综合评估：第三部分图标数据部分==========================");
        String  partThreePrompt = getThreePrompt(elderAssessmentDto);
        String partThreeString = aiReportChatClient.prompt().user(partThreePrompt).call().content();
        partThreeString =JSONFormatUtils.stripMarkdownCodeFence(partThreeString);
        JSONObject jsonThreeObject = JSONUtil.parseObj(partThreeString);// 将json数据转换成json对象
        setAssessmentData(healthAssessmentReport,jsonThreeObject);// 评估报告的json数据 注入到healthAssessmentReport中
        //   4 评估结果  第一部分
        log.info("==============老人评估结果数据部分：第一部分基本信息展示数据==========================");
        String  partOnePrompt = getOnePrompt(elderAssessmentDto,healthAssessmentReport);// 获取prompt
        //  提示词带有``` 或者  ```json   都替换调
        String jsonBasicString = aiReportChatClient.prompt().user(partOnePrompt).call().content();
        jsonBasicString = JSONFormatUtils.stripMarkdownCodeFence(jsonBasicString);
        JSONObject jsonBasicObject = JSONUtil.parseObj(jsonBasicString);// 将json数据转换成json对象
        setAssessmentData(healthAssessmentReport,jsonBasicObject);// 评估报告的json数据 注入到healthAssessmentReport中
        healthAssessmentReportService.save(healthAssessmentReport);

        //  同步健康列表信息    核心建议。评估状态 已经完成
        HealthAssessment healthAssessment = new HealthAssessment();
        healthAssessment.setId(assessmentId);
        healthAssessment.setEvaluationProgress(1);//评估状态已完成
        healthAssessment.setCoreSuggestion(healthAssessmentReport.getCoreSuggestion());// 设置核心建议
        updateById(healthAssessment);
        return assessmentId;//  healthAssessment_Id
    }

    @Override
    public Map<String, Object> getElderInfoById(Long id) {
        //  根据健康评估id 查询采集表信息  封装到Map中
        String basicInfo = healthAssessmentDataCollectionService
                .selectHealthAssessmentDataCollectionById(id)
                .getBasicInfo();

        HealthAssessment healthAssessment = getById(id);
        Map<String, Object> bean = JSONUtil.toBean(basicInfo, Map.class);
        bean.put("coreSuggestion", healthAssessment.getCoreSuggestion());
        bean.put("phone",bean.get("elderContact"));// 老人电话
        bean.put("idCardNo",bean.get("idCard"));// 身份证
        bean.put("name",healthAssessment.getElderName());// 老人姓名
        return bean;
    }


    private String getTwoPrompt(ElderAssessmentDto elderAssessmentDto, HealthAssessmentReport healthAssessmentReport) {
        String prompt= """
            ## 老人评估的的信息：
            - 日常生活活动分级：%s
            - 精神状态分级：%s
            - 感知觉与沟通分级：%s
            - 社会参与分级：%s
            - 跌倒次数：%s
            - 噎食次数：%s
            - 自杀次数：%s
            - 走失次数：%s
            - 昏迷次数：%s
            - 痴呆疾病：%s
            - 精神疾病：%s
            - 是否确诊为认知障碍：%s
     
            ## 评估规则1：
            - 能力完好：
                日常生活活动、精神状态、感知觉与沟通分级均为0，社会参与分级为0或1
            - 轻度失能：
                日常生活活动分级为0，但精神状态、感知觉与沟通中至少一项分级为1及以上，或社会参与的分级为2；
                或日常生活活动分级为1，精神状态、感知觉与沟通、社会参与中至少有一项的分级为0或1
            - 中度失能：
                日常生活活动分级为1，但精神状态、感知觉与沟通、社会参与均为2，或有一项为3；
                或日常生活活动分级为2，且精神状态、感知觉与沟通、社会参与中有1-2项的分级为1或2
            - 重度失能：
                日常生活活动的分级为3；
                或日常生活活动、精神状态、感知觉与沟通、社会参与分级均为2；
                或日常生活活动分级为2，且精神状态、感知觉与沟通、社会参与中至少有一项分级为3
         
            ## 评估原则2：
            1.有认知障碍/痴呆、精神疾病者，在原有能力级别上提高一个等级；
            2.近30天内发生过2次及以上跌倒、噎食、自杀、走失者，在原有能力级别上提高一个等级；
            3.处于昏迷状态者，直接评定为重度失能；
            4.若初步等级确定为“3重度失能”，则不考虑上述1-3中各情况对最终等级的影响，等级不再提高
     
            ## 匹配规则
            1. 请根据老人的评估信息与规则1逐条进行比对，判断老人属于哪一种能力
            2. 然后拿老人的评估信息逐条与规则2进行比对，再次判断老人属于哪一种能力。
            3. 如果两次评级不一样，升级的理由是什么，理由只需要填写评估原则2 的一条或多条内容，把内容输出到reason中，不需要说明分析理由
            4. 结合评估的原则，给出老人的两次评级，不需要输出分析过程，只需要输出json格式，不要出现markdown语法
            格式为：
            {
                "preLevel": "能力完好|轻度失能|中度失能|重度失能",
                "finalLevel": "能力完好|轻度失能|中度失能|重度失能",
                "reason":"评估原则2中一条或多条"
            }
            """;
        prompt = String.format(prompt,
                elderAssessmentDto.getDailyLivingActivities().getAbilityRating(),//日常生活活动分级
                elderAssessmentDto.getMentalState().getAbilityRating(),//精神状态分级
                elderAssessmentDto.getPerceptionAndCommunication().getAbilityRating(),//感知觉与沟通分级
                elderAssessmentDto.getSocialParticipation().getAbilityRating(),//社会参与分级
                elderAssessmentDto.getHealthAssessmentDto().getRecent30Days().getFall(),// 近30天内发生过2次及以上跌倒、噎食、自杀、走失者
                elderAssessmentDto.getHealthAssessmentDto().getRecent30Days().getChoking(),// 近30天内发生过2次及以上窒息
                elderAssessmentDto.getHealthAssessmentDto().getRecent30Days().getSuicideAttempt(),// 近30天内发生过自杀者
                elderAssessmentDto.getHealthAssessmentDto().getRecent30Days().getLost(),// 近30天内发生过2次及以上走失者,
                elderAssessmentDto.getHealthAssessmentDto().getRecent30Days().getComa(),// 近30天内发生过一次或2次以上昏迷者
                elderAssessmentDto.getHealthAssessmentDto().getDiseaseDiagnosis().getDementia(),//痴呆疾病
                elderAssessmentDto.getHealthAssessmentDto().getDiseaseDiagnosis().getMentalIllness(),//精神疾病
                elderAssessmentDto.getMentalState().getClockDrawingTest().getResult());

        //  填充数据
        healthAssessmentReport.setDailyActivityLevel(elderAssessmentDto.getDailyLivingActivities().getAbilityRating());//日常活动分级
        healthAssessmentReport.setMentalStatusLevel(elderAssessmentDto.getMentalState().getAbilityRating());//精神状态分级
        healthAssessmentReport.setPerceptionCommunicationLevel(elderAssessmentDto.getPerceptionAndCommunication().getAbilityRating());//
        healthAssessmentReport.setSocialParticipationLevel(elderAssessmentDto.getSocialParticipation().getAbilityRating());//社会参与分级
        //  返回提示词
        return prompt;
    }

    private String getThreePrompt(ElderAssessmentDto elderAssessmentDto) {
        String   prompt= """
                    请以一个专业医生的视角来分析这份体检报告，报告中包含了一些异常数据，我需要您对这些数据进行解读，并给出相应的健康建议。
                    体检内容如下：
                     %s
                    要求：
                    1. 提取体检报告中的“总检日期”；
                    2. 通过临床医学、疾病风险评估模型和数据智能分析，给该用户的风险等级和健康指数给出结果。风险等级分为：健康、提示、风险、危险、严重危险。健康指数范围为0至100分；
                    3. 对于体检报告有异常数据，请列出（异常数据的结论、体检项目名称、检查结果、参考值、单位、异常解读、建议）这8字段。解读异常数据，解决这些数据可能代表的健康问题或风险。分析可能的原因，包括但不限于生活习惯、饮食习惯、遗传因素等。基于这些异常数据和可能的原因，请给出具体的健康建议，包括饮食调整、运动建议、生活方式改变以及是否需要进一步检查或治疗等。
                    结论格式：异常数据的结论：肥胖，体检项目名称：体重指数BMI，检查结果：29.2，参考值>24，单位：-。异常解读：体重超标包括超重与肥胖。体重指数（BMI）=体重（kg）/身⾼（m）的平⽅，BMI≥24为超重，BMI≥28为肥胖；男性腰围≥90cm和⼥性腰围≥85cm为腹型肥胖。体重超标是⼀种由多因素（如遗传、进⻝油脂较多、运动少、疾病等）引起的慢性代谢性疾病，尤其是肥胖，已经被世界卫⽣组织列为导致疾病负担的⼗⼤危险因素之⼀。AI建议：采取综合措施预防和控制体重，积极改变⽣活⽅式，宜低脂、低糖、⾼纤维素膳⻝，多⻝果蔬及菌藻类⻝物，增加有氧运动。若有相关疾病（如⾎脂异常、⾼⾎压、糖尿病等）应积极治疗。
                    4. 根据这个体检报告的内容，分别是给人体的8大系统打分，每项满分为100分，8大系统分别为：呼吸系统、消化系统、内分泌系统、免疫系统、循环系统、泌尿系统、运动系统、感官系统
                    5. 给体检报告做一个总结，总结格式：体检报告中尿蛋⽩、癌胚抗原、⾎沉、空腹⾎糖、总胆固醇、⽢油三酯、低密度脂蛋⽩胆固醇、⾎清载脂蛋⽩B、动脉硬化指数、⽩细胞、平均红细胞体积、平均⾎红蛋⽩共12项指标提示异常，尿液常规共1项指标处于临界值，⾎脂、⾎液常规、尿液常规、糖类抗原、⾎清酶类等共43项指标提示正常，综合这些临床指标和数据分析：肾脏、肝胆、⼼脑⾎管存在隐患，其中⼼脑⾎管有“⾼危”⻛险；肾脏部位有“中危”⻛险；肝胆部位有“低危”⻛险。
            
                    # 输出要求：
                    最后，将以上结果输出为纯JSON格式，不要包含其他的文字说明，也不要出现Markdown语法相关的文字，所有的返回结果都是json，注意双引号的单引号的配合使用，详细格式如下：
           
                    {
                      "healthScore": XX.XX,
                      "riskLevel": "健康|提示|风险|危险|严重危险",
                      "abnormalAnalysis": [
                        {
                          "conclusion": "异常数据的结论",
                          "examinationItem": "体检项目名称",
                          "result": "检查结果",
                          "referenceValue": "参考值",
                          "unit": "单位",
                          "interpret":"对于异常的结论进一步详细的说明",
                          "advice":"针对于这一项的异常，给出一些健康的建议"
                        }
                      ],
                      "systemScore": {
                        "breathingSystem": XX,
                        "digestiveSystem": XX,
                        "endocrineSystem": XX,
                        "immuneSystem": XX,
                        "circulatorySystem": XX,
                        "urinarySystem": XX,
                        "motionSystem": XX,
                        "senseSystem": XX
                      },
                      "reportSummary": "体检报告的总结"
                    }
                    """;
        //  pdf下载 ， 然后 转换成文本字符
        InputStream inputStream = fileStorageService.download(elderAssessmentDto.getHealthAssessmentDto().getRecent30Days().getMedicalReport());
        //  InputStream inputStream = fileStorageService.download("pdf文件URL");
        //  pdf 转换成 文本字符
        String  pdfText = PDFUtil.pdfToString(inputStream);
        // 替换掉pdf中的内容
        prompt = String.format(prompt, pdfText);
        return prompt;
    }


    //  老人健康评估结构  第一部分提示词
    private String getOnePrompt(ElderAssessmentDto elderAssessmentDto,HealthAssessmentReport healthAssessmentReport) {
        String prompt = """
            # 业务规则 
            ## 输入数据的字段说明
            用户将提供以下信息（含义如下）：
            - ability_final_level=%s：老年人能力最终等级，ability_final_level的取值： 0=能力完好, 1=轻度失能, 2=中度失能, 3=重度失能
            - daily_living_scores=%s：日常生活活动（A.4）各分项得分（进食、洗澡、修饰、穿衣、如厕、床椅转移、平地行走、上下楼梯等），每项 0-10 或 0-5 分
            - mental_scores=%s：精神状态（A.5）各分项得分（认知功能、攻击行为、抑郁症状等）
            - perception_scores=%s：感知觉与沟通（A.6）各分项得分（意识水平、视力、听力、沟通能力）
            - social_scores=%s：社会参与（A.7）各分项得分
            - diseases=%s：疾病诊断（A.2.13），如痴呆类型及程度、精神疾病、高血压、糖尿病等
            - accidents=%s：意外事件（A.2.14），30天内跌倒、走失、噎食、自杀次数
            - change_clause=%s：等级变更条款（C.3）是否生效（例如是否有认知障碍/精神疾病，30天内≥2次意外，昏迷等）
            - health_indicators=%s：关键健康指标（血压、血糖、肢体功能损伤如偏瘫、并发症等）
            - vital_status=%s：婚姻状况（A.2.9）、居住情况（A.2.10）、信息提供者关系（A.3.2）
            - admission_status_input=%s：当前入住情况（未入住/已入住/待入住）
                            
            ## 输出 JSON 的键和值生成规则
                            
            ### 1. `"core_suggestion"`
            - **规则**：
              - 若 `ability_final_level` 为 0 或 1，且无严重精神行为问题（如攻击行为≥1分），且无频繁意外（跌倒/走失/噎食/自杀≤1次） → `"建议入住：core_suggestion=1"`
              - 若 `ability_final_level` ≥ 2 → `"建议入住：core_suggestion=1"`
              - 若完全自理（ability_final_level=0 且无疾病无风险） → `"不建议入住：core_suggestion=0"`（极少出现）
              - 默认（大多数老年人评估） → `"建议入住：core_suggestion=1"`
            - 示例输出: `"core_suggestion=0或者1"` 说明：0-不建议入住，1-建议入住
                            
            ### 2. `"suggestion_description"`
            - **规则**：用一句话或短段落描述：“老人基础健康状况稳定，日常生活能部分自理” 或根据实际填写。必须包含：
              - 能力等级描述（如“轻度失能”“中度失能”）
              - 最主要的失能领域（如“日常生活活动重度受损”）
              - 关键健康风险（如“高血压”“跌倒高风险”）
            - 示例输出: `"老人基础健康状况稳定，日常生活能部分自理"`
                            
            ### 3. `"recommended_care_level"`
            - **规则**：
              - 基础等级 = 根据 `ability_final_level` 映射：0→“自理护理”，1→“一级护理”，2→“二级护理”，3→“三级护理”
              - 若 `change_clause` 生效（如中度及以上痴呆、30天内≥2次意外、昏迷） → 在基础等级上升一级（例如一级→二级，二级→三级，三级→特殊护理）
              - 若 `health_indicators` 中包含“需频繁医疗干预”（如重度糖尿病伴并发症、需长期输液） → 直接升级为“三级护理”或“特殊护理”
            - 示例输出: `"一级护理等级"`
                            
            ### 4. `"recommended_room_type"`
            - **规则**：可组合多个关键词，用中文描述。
              - 如果 `ability_final_level` == 3 → 优先包含“靠近护理站”
              - 如果 `daily_living_scores` 中“床椅转移” == 0 → “护理床房型”；如果“平地行走”≤5 → “无障碍房型”
              - 如果 `perception_scores` 中“视力”≥3 或“听力”≥3 → “无障碍+呼叫系统便捷房型”；如果“意识水平”≥2（昏睡） → “监护型房型”
              - 如果 `mental_scores` 中“攻击行为”≥2（每周多次） → “单人隔离房型”；如果“认知功能”≥2（痴呆） → “防走失房型（门禁、定位）”
              - 如果 `accidents` 中“走失”≥1 → “防走失房型”；“跌倒”≥2 → “防滑、无台阶房型”
              - 如果 `health_indicators` 包含“需吸氧/医疗设备” → “带医疗接口房型”
            - 示例输出: `"监护型房型或者防走失房型"`,输出房型名称即可，长度不可超过50个字符。
                            
            ### 5. `"care_focus"`
            - **规则**：生成 3-5 条，每条用分号分隔。逐条生成：
              - 遍历 `daily_living_scores` 中得分≤5 的项目：例如“进食0分” → “协助进食”；“如厕5分” → “辅助整理衣裤”；“床椅转移≤10分” → “起身转移时全程扶，预防跌倒”
              - 如果 `mental_scores` 中“认知功能”≥2 → “每日进行15分钟记忆力训练”；“攻击行为”≥1 → “情绪安抚”；“抑郁症状”≥2 → “自杀风险干预”
              - 如果 `perception_scores` 中“意识水平”==1（嗜睡） → “定时唤醒”；“视力”==3（辨认物体困难） → “视觉辅助”；“沟通”==3（无法表达） → “非语言沟通训练”
              - 如果 `diseases` 包含“痴呆” → “记忆唤醒”；“精神疾病” → “专业精神照护”；“高血压” → “血压管控：每日早晚固定时间监测，记录波动情况”
              - 如果 `accidents` 包含“跌倒”≥1 → “防跌倒（防滑、扶手）”；“噎食”≥1 → “防噎食（喂食慢、食物切小块）”；“走失”≥1 → “定位监护”
              - 如果 `health_indicators` 包含“糖尿病足” → “足部护理”；“偏瘫” → “康复训练”；“压疮风险” → “皮肤护理”
            - 示例输出: `"血压管控：每日早晚固定时间监测，记录波动情况；肢体协助：起身、转移时全程扶，预防跌倒；认知干预：每日进行15分钟记忆力训练"`
                            
            ### 6. `"diet_suggestion"`
            - **规则**：
              - 若 `daily_living_scores` 中“进食”==0 → 包含“鼻饲/流食”
              - 若“进食”==5 → “易咀嚼食物”
              - 若 `accidents` 中“噎食”≥1 → “防噎食饮食（小块、无粘性）”
              - 若 `diseases` 包含“糖尿病” → “低糖”；“高血压” → “低盐”；“痴呆” → “易吞咽、营养均衡”
              - 若 `health_indicators` 包含“血脂高” → “低脂”；“肾功能异常” → “低蛋白”；“贫血” → “高蛋白、补铁”
            - 示例输出: `"低盐低脂饮食，控制主食摄入量，避免高糖食物"`
                            
            ### 7. `"psychological_care"`
            - **规则**：
              - 若 `mental_scores` 中“抑郁症状”≥1 → “情绪疏导、兴趣激发”；“攻击行为”≥1 → “耐心沟通、避免刺激”；“认知功能”≥2 → “怀旧疗法、熟悉环境陪伴”
              - 若 `social_scores` 中“社会交往能力”≥3 → “逐步引导社交”；“人物定向”≥3 → “亲情唤醒”
              - 若 `vital_status` 中“婚姻状况”为丧偶/离婚 或“居住情况”为独居 → “增加互动频率、情感陪伴”
              - 若 `health_indicators` 包含“慢性疼痛” → “疼痛管理+心理安抚”；“重大疾病确诊” → “情绪支持”
            - 示例输出: `"多关注老人情绪变化，每日进行不少于10分钟的一对一沟通，鼓励参与集体社交活动，缓解入住适应期焦虑"`
                            
            ### 8. `"family_cooperation"`
            - **规则**：
              - 默认包含：“定期探视，配合机构反馈老人居家情况及心理状态；及时补充老人常用物品、药品，告知老人既往特殊生活习惯；配合参与阶段性评估沟通，确认照护方案调整意见”
              - 若 `diseases` 包含“痴呆” → 增加“家属常探望强化记忆”
              - 若 `diseases` 包含“精神疾病” → 增加“家属告知既往病史、情绪触发点”
              - 若 `mental_scores` 中“抑郁”≥1 → 增加“家属多陪伴聊天”
              - 若 `accidents` 中“跌倒”≥1 → 增加“家属提供防滑鞋、协助记录意外细节”
              - 若 `health_indicators` 包含“血糖波动大” → 增加“家属监督用药、饮食控制”
            - 示例输出: `"定期探视，配合机构反馈老人居家情况及心理状态；及时补充老人常用物品、药品，告知老人既往特殊生活习惯；配合参与阶段性评估沟通，确认照护方案调整意见"`
                            
            ### 9. `"institution_preparation"`
            - **规则**：
              - 若 `ability_final_level` == 3 → “准备护理床、导尿管护理用品、24小时监护人力”；==1/2 → “准备辅助器具（拐杖、放大镜）”
              - 若 `daily_living_scores` 中“进食”==0 → “鼻饲管、流食餐具”；“如厕”≤5 → “卫生间扶手”；“床椅转移”≤5 → “转移辅助器”
              - 若 `perception_scores` 中“视力”≥3 → “放大镜、高亮度照明”；“听力”≥3 → “助听设备、文字提示牌”；“沟通”≥3 → “手势/图片沟通卡”
              - 若 `mental_scores` 中“攻击行为”≥2 → “安全防护装备（防抓手套）”；“认知功能”≥2 → “防走失手环、熟悉的生活用品”
              - 若 `accidents` 中“跌倒”≥1 → “防滑垫、床边护栏”；“噎食”≥1 → “海姆立克急救设备”；“自杀”≥1 → “移除尖锐物品”
              - 若 `health_indicators` 包含“需医疗设备” → “血糖仪、氧气瓶、输液架”；“压疮风险” → “减压床垫”；“过敏史” → “过敏警示标识”
            - 示例输出: `"提前准备轮椅、助行器等辅助器具；房间配置：靠近护理站，卫生间安装扶手、放置防滑垫；照护人员适配：安排有高血压照护经验的护理人员负责日常照护"`
                            
            ### 10. `"check_in_status"`
            - **规则**：直接输出输入数据中的 `admission_status_input` 字段值。若未提供，默认为 `"0"`。
            - 示例输出: `"check_in_status=0或者1"` 说明：0表示未入住，1表示已入住  2 表示待入住
                            
            # 输出格式要求
            - 仅输出一个合法的 JSON 对象，不要包含任何其他文字。
            - JSON 的键必须严格使用上述双引号内的名称，共10个键（注意：没有“用药注意事项”）。
            - 字符串内的换行符统一转为空格，双引号内内容若包含双引号需转义。
                            
            # 示例输出json格式结构
            {
              "core_suggestion": "1",
              "suggestion_description": "老人基础健康状况稳定，日常生活能部分自理",
              "recommended_care_level": "一级护理等级",
              "recommended_room_type": "标准双人间",
              "care_focus": "血压管控：每日早晚固定时间监测；肢体协助：起身转移时全程扶；认知干预：每日15分钟记忆力训练",
              "diet_suggestion": "低盐低脂饮食，控制主食摄入量，避免高糖食物",
              "psychological_care": "多关注情绪变化，每日一对一沟通不少于10分钟，鼓励参与集体活动",
              "family_cooperation": "定期探视，反馈居家情况；补充常用物品药品；配合阶段性评估",
              "institution_preparation": "准备轮椅、助行器；房间靠近护理站，卫生间扶手防滑垫；安排高血压照护经验的护理员",
              "check_in_status": "1"
            }
            """;
        String abilityFinalLevel = healthAssessmentReport.getFinalAbilityLevel(); //  能力评估 等待填写
        String dailyLivingScores = JSONUtil.toJsonStr(elderAssessmentDto.getDailyLivingActivities());// 日常活动
        String mentalScores = JSONUtil.toJsonStr(elderAssessmentDto.getMentalState());// 精神状态
        String perceptionScores = JSONUtil.toJsonStr(elderAssessmentDto.getPerceptionAndCommunication());// 感知觉及沟通
        String socialScores = JSONUtil.toJsonStr(elderAssessmentDto.getSocialParticipation());// 社会参与

        HealthAssessmentDto healthAssessment = elderAssessmentDto.getHealthAssessmentDto();
        String diseases = healthAssessment != null ? JSONUtil.toJsonStr(healthAssessment.getDiseaseDiagnosis()) : "";
        String accidents = healthAssessment != null ? JSONUtil.toJsonStr(healthAssessment.getRecent30Days()) : "";

        String changeClause = "";// 改变条款
        String healthIndicators = "";// 健康指标

        BasicInfo basicInfo = elderAssessmentDto.getBasicInfo();
        String vitalStatus = basicInfo != null ?
                String.format("婚姻状况:%s, 居住情况:%s, 信息提供者关系:%s",
                        basicInfo.getMaritalStatus(),
                        basicInfo.getLivingSituation(),
                        basicInfo.getRelationshipWithElder()) : "";

        String admissionStatusInput = "0"; // 入住状态  0未入住  1已入住  2待入住

        prompt = String.format(prompt,
                abilityFinalLevel,
                dailyLivingScores,
                mentalScores,
                perceptionScores,
                socialScores,
                diseases,
                accidents,
                changeClause,
                healthIndicators,
                vitalStatus,
                admissionStatusInput
        );

        return prompt;
    }


    private void setAssessmentData(HealthAssessmentReport healthAssessmentReport, JSONObject jsonObject) {

        //第二部分数据填充
        if (jsonObject.containsKey("preLevel")) {
            String preLevel = jsonObject.getStr("preLevel");// 评估初步等级
            healthAssessmentReport.setInitialAbilityLevel(preLevel);
        }
        if (jsonObject.containsKey("finalLevel")) {
            String finalLevel = jsonObject.getStr("finalLevel");// 评估终极等级
            healthAssessmentReport.setFinalAbilityLevel(finalLevel);
        }

        if (jsonObject.containsKey("reason")) {
            String reason = jsonObject.getStr("reason");//理由
            healthAssessmentReport.setLevelChangeReason(reason);
        }
        // 第三部分 数据填充
        //  第三部分数据填充
        if (jsonObject == null) {
            throw new BaseException("健康报告数据为空");
        }

        // 健康评分
        if (jsonObject.containsKey("healthScore")) {
            healthAssessmentReport.setHealthScore(jsonObject.getStr("healthScore"));
        }

        // 风险等级
        if (jsonObject.containsKey("riskLevel")) {
            healthAssessmentReport.setRiskLevel(jsonObject.getStr("riskLevel"));
        }

        // 报告总结
        if (jsonObject.containsKey("reportSummary")) {
            healthAssessmentReport.setReportSummary(jsonObject.getStr("reportSummary"));
        }

        // 异常数据分析 - 将异常数据数组转换为JSON字符串存储
        if (jsonObject.containsKey("abnormalAnalysis")) {
            JSONArray abnormalDataArray = jsonObject.getJSONArray("abnormalAnalysis");
            if (abnormalDataArray != null && !abnormalDataArray.isEmpty()) {
                // 将JSONArray直接转换为JSON字符串存储
                healthAssessmentReport.setAbnormalAnalysis(abnormalDataArray.toString());
            }
        }

        // 健康系统分值 - 将各系统分数转换为JSON字符串存储
        if (jsonObject.containsKey("systemScore")) {
            JSONObject systemScoreObject = jsonObject.getJSONObject("systemScore");
            if (systemScoreObject != null) {
                // 将JSONObject直接转换为JSON字符串存储
                healthAssessmentReport.setSystemScore(systemScoreObject.toString());
            }
        }

        //  第一部分数据填充
        //        json数据 注入到healthAssessmentReport中
        if (jsonObject.containsKey("core_suggestion")) {
            healthAssessmentReport.setCoreSuggestion(jsonObject.getInt("core_suggestion"));// 核心建议 0或者1
        }
        // 健康建议
        if (jsonObject.containsKey("suggestion_description")) {
            healthAssessmentReport.setSuggestionDescription(jsonObject.getStr("suggestion_description"));// 健康建议
        }

        // 建议等级
        if (jsonObject.containsKey("recommended_care_level")) {
            healthAssessmentReport.setRecommendedCareLevel(jsonObject.getStr("recommended_care_level"));// 建议等级
        }
        //  建议房型
        if (jsonObject.containsKey("recommended_room_type")) {
            healthAssessmentReport.setRecommendedRoomType(jsonObject.getStr("recommended_room_type"));// 建议房间类型
        }

        //  关照焦点
        if (jsonObject.containsKey("care_focus")) {
            healthAssessmentReport.setCareFocus(jsonObject.getStr("care_focus"));// 关照焦点
        }

        //  饮食建议
        if (jsonObject.containsKey("diet_suggestion")) {
            healthAssessmentReport.setDietSuggestion(jsonObject.getStr("diet_suggestion"));// 饮食建议
        }

        // 心理建议
        if (jsonObject.containsKey("psychological_care")) {
            healthAssessmentReport.setPsychologicalCare(jsonObject.getStr("psychological_care"));// 心理建议
        }
        // 家庭合作建议
        if (jsonObject.containsKey("family_cooperation")) {
            healthAssessmentReport.setFamilyCooperation(jsonObject.getStr("family_cooperation"));// 家庭合作建议
        }
        // 机构准备建议
        if (jsonObject.containsKey("institution_preparation")) {
            healthAssessmentReport.setInstitutionPreparation(jsonObject.getStr("institution_preparation"));// 机构准备建议
        }
        // 入住状态
        if (jsonObject.containsKey("check_in_status")) {
            healthAssessmentReport.setCheckInStatus(jsonObject.getInt("check_in_status"));// 入住状态
        }
    }
}
