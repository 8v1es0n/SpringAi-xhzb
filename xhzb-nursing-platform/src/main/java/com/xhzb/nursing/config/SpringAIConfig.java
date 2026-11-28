package com.xhzb.nursing.config;

import com.xhzb.common.constant.SystemConstants;
import com.xhzb.nursing.service.impl.RedisChatMemoryImpl;
import com.xhzb.nursing.tool.XhzbTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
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
}
