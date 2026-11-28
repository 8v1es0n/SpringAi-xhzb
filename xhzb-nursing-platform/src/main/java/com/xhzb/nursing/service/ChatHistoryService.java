package com.xhzb.nursing.service;

import java.util.List;

public interface ChatHistoryService {


    /**
     * 保存聊天历史
     * @param userId
     * @param chatId
     */
    public void save(Long userId,String chatId);

    /**
     * 获取会话列表
     * @return  返回ids列表
     */
    List<String> getChatIds(Long userId);

    /**
     * 删除会话
     * @param chatId    聊天id
     */
    void delChatHistory(String chatId);
}
