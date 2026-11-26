package com.xhzb.nursing.controller;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai")
public class ChatController {
    @Autowired
    private ChatClient chatClient;
    @Autowired
    private ChatClient deepSeekChatClient;

    /**
     * 阻塞式输出聊天
     * @param prompt    用户提示词
     * @return  返回AI回答
     */
/*    @PostMapping("/chat")
    public String chat(String prompt){
        return chatClient.prompt().user(prompt).call().content();
    }*/

    /**
     * 流式输出聊天
     * @param prompt    用户提示词
     * @return  返回AI回答
     */
/*    @PostMapping("/chat")
    public Flux<String> chat(String prompt){
        return chatClient.prompt().user(prompt).stream().content();
    }*/

    /**
     * 流式输出聊天
     * @param prompt    用户提示词
     * @return  返回AI回答
     */
/*    @PostMapping("/chat")
    public Flux<String> chat(String prompt){
        return chatClient.prompt().user(prompt).stream().content();
    }*/

    /**
     * 调用deepseek进行聊天
     * @param prompt
     * @return
     */
    @PostMapping("/chat")
    public Flux<String> chat(String prompt){
        return deepSeekChatClient.prompt().user(prompt).stream().content();
    }
}
