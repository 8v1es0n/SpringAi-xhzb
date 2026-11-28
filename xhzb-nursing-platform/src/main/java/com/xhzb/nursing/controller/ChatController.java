package com.xhzb.nursing.controller;


import com.xhzb.common.core.domain.AjaxResult;
import com.xhzb.common.utils.SecurityUtils;
import com.xhzb.nursing.domain.vo.MessageVO;
import com.xhzb.nursing.service.ChatHistoryService;
import com.xhzb.nursing.service.impl.RedisChatMemoryImpl;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/ai")
public class ChatController {
    @Autowired
    private ChatClient chatClient;
    @Autowired
    private ChatClient deepSeekChatClient;
    @Autowired
    private ChatHistoryService chatHistoryService;
    @Autowired
    private RedisChatMemoryImpl redisChatMemory;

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
/*    @PostMapping("/chat")
    public Flux<String> chat(String prompt){
        return deepSeekChatClient.prompt().user(prompt).stream().content();
    }*/

    /**
     * 与AI进行聊天并实现了会话记忆
     * @param prompt    用户提示词
     * @param chatId    聊天id
     * @return      返回AI回复
     */
    @PostMapping("/chat")
    public Flux<String> chat(String prompt,String chatId) {
        Long userId = SecurityUtils.getUserId();//   当前登录的用户id
        chatHistoryService.save(userId,chatId);//  redis 保存会话id
        return deepSeekChatClient.prompt().user(prompt)
                .advisors(a->a.param(ChatMemory.CONVERSATION_ID,chatId))// 添加会话id 到上下文中
                .stream().content();
    }

    /**
     * 获取会话列表
     * @return  返回ids列表
     */
    @GetMapping("/history")
    public AjaxResult getChatIds(){

        //获取当前登录人的id
        Long userId = SecurityUtils.getUserId();
        List<String> ids = chatHistoryService.getChatIds(userId);
        return AjaxResult.success(ids);
    }

    @GetMapping("/history/{chatId}")
    public AjaxResult getChatHistory(@PathVariable String chatId){

        List<Message> messages = redisChatMemory.get(chatId);
        if(null != messages && !messages.isEmpty()){
            List<MessageVO> list = messages.stream().map(MessageVO::new).toList();
            return AjaxResult.success(list);
        }
        return AjaxResult.success();
    }

    /**
     * 删除会话
     * @param chatId    聊天id
     * @return      返回结果
     */
    @DeleteMapping("/history/{chatId}")
    public AjaxResult delHistory(@PathVariable String chatId){

        chatHistoryService.delChatHistory(chatId);
        redisChatMemory.clear(chatId);
        return AjaxResult.success();
    }
}
