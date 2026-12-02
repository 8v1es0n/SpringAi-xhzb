package com.xhzb.nursing.config;

import com.xhzb.common.constant.SystemConstants;
import com.xhzb.nursing.service.impl.ChatHistoryServiceImpl;
import com.xhzb.nursing.service.impl.RedisChatMemoryImpl;
import com.xhzb.nursing.tool.XhzbTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringAIConfig {
    /**
     * 创建并返回一个ChatClient的spring bean实例
     * @param openAiChatModel
     * @return
     */
    @Bean
    public ChatClient chatClient(OpenAiChatModel openAiChatModel){
        return ChatClient.builder(openAiChatModel).defaultSystem("你是一个动物学专家").build();
    }

    /**
     * 创建并返回一个DeepSeekChatModel的spring bean实例
     * @param deepSeekChatModel
     * @return
     */
    @Bean
    public ChatClient deepSeekChatClient(DeepSeekChatModel deepSeekChatModel, XhzbTools xhzbTools,
                                         RedisChatMemoryImpl redisChatMemory){
        return ChatClient.builder(deepSeekChatModel)
                .defaultSystem(SystemConstants.prompt)
                .defaultTools(xhzbTools)
                .defaultAdvisors(new SimpleLoggerAdvisor(), MessageChatMemoryAdvisor.builder(redisChatMemory).build()) // 添加默认的advisors记录日志
                .build();
    }

    //  拆分策略配置
    @Bean
    public  TokenTextSplitter tokenTextSplitter(){
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(650)              // ★ 400→650 token ≈ 420~540 汉字，刚好装下一个小节
                .withMinChunkSizeChars(120)      // ★ 350→120，让句末截断逻辑真正生效
                .withMinChunkLengthToEmbed(10)   // ★ 5→10，过滤 [empty]/空表行残渣
                .withMaxNumChunks(10000)
                .withKeepSeparator(true)         // ★ 保持 true，表格/列表命脉
                .build();
        return splitter;
    }


    @Bean
    public ChatClient openAiChatClient(OpenAiChatModel openAiChatModel, VectorStore vectorStore,
                                       RedisChatMemoryImpl redisChatMemory) {

        // 检索rag的数据对象： 该对象会将用户提示词+rag关联的向量数据--->一起发送给大模型
        QuestionAnswerAdvisor questionAnswerAdvisor = QuestionAnswerAdvisor
                .builder(vectorStore)
                .searchRequest(SearchRequest.builder()
                        .similarityThreshold(0.7d)
                        .topK(3)
                        .build())
                .build();

        return ChatClient
                .builder(openAiChatModel)
                .defaultSystem("你的名字叫小智，专门为养老院的员工进行服务，回答要特别客气！")
                .defaultAdvisors(new SimpleLoggerAdvisor(),
                        MessageChatMemoryAdvisor.builder(redisChatMemory).build(),
                        questionAnswerAdvisor)
                .build();
    }

    @Bean
    public ChatClient aiReportChatClient(OpenAiChatModel openAiChatModel) {
        return ChatClient
                .builder(openAiChatModel)
                .defaultSystem("你是一个健康评估专家，专门用来评估老人的健康情况")
                .build();
    }
}