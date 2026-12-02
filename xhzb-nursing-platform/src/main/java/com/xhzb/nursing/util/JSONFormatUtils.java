package com.xhzb.nursing.util;


import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 大模型返回内容清洗工具类
 * 用于去除 Markdown 中的代码块标记（``` 或 ```json 等），输出纯净内容
 */
public class JSONFormatUtils {

    /**
     * 去除 Markdown 代码块标记，保留内部实际内容
     * 例如：
     * 输入：```json\n{"name":"test"}\n```
     * 输出：{"name":"test"}
     *
     * @param markdownContent 可能包含代码块标记的原始字符串
     * @return 去除代码块标记后的纯净内容
     */
    public static String stripMarkdownCodeFence(String markdownContent) {
        if (markdownContent == null || markdownContent.isEmpty()) {
            return markdownContent;
        }

        // 匹配三种常见情况：```json ... ```、``` ... ```、```任意语言标识 ... ```
        // (?s) 让 . 匹配包括换行符在内的所有字符
        // 非贪婪匹配 (.*?) 确保捕获最近的结束 ```
        // 语言标识部分 \w* 匹配可能的语言名称（如 json、javascript 等）
        Pattern pattern = Pattern.compile("(?s)```(?:\\w*)?\\s*(.*?)```");
        Matcher matcher = pattern.matcher(markdownContent);

        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            // 将捕获组1（代码块内部内容）追加，并进行必要的 trim（可选）
            String innerContent = matcher.group(1).trim();
            result.append(innerContent);
        }

        // 如果没有匹配到任何代码块，则原样返回原始内容
        if (result.length() == 0) {
            return markdownContent;
        }

        return result.toString();
    }

    /**
     * 更激进的清洗：去除所有代码块标记，连代码块外的普通文本也保留（不推荐普通使用）
     * 因为大模型通常整个返回就是一个代码块，此方法适合包含多个代码块的情况
     *
     * @param markdownContent 原始字符串
     * @return 替换掉所有代码块标记后的内容
     */
    public static String removeAllCodeFences(String markdownContent) {
        if (markdownContent == null || markdownContent.isEmpty()) {
            return markdownContent;
        }

        // 将每个代码块标记替换为其内部内容（不删除外部文本）
        Pattern pattern = Pattern.compile("(?s)```(?:\\w*)?\\s*(.*?)```");
        Matcher matcher = pattern.matcher(markdownContent);

        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(sb, Matcher.quoteReplacement(matcher.group(1).trim()));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    // 简单测试
    public static void main(String[] args) {
        String test1 = "```json\n{\"name\":\"智能手环\",\"price\":199}\n```";
        System.out.println("测试1: " + stripMarkdownCodeFence(test1));
        // 输出: {"name":"智能手环","price":199}

        String test2 = "这是普通文本\n```\n内部内容\n```\n结尾";
        System.out.println("测试2: " + stripMarkdownCodeFence(test2));
        // 输出: 内部内容 （注意外部文本被丢弃，因为只取了代码块内容）
        // 若希望保留外部文本，可使用 removeAllCodeFences 方法
        System.out.println("测试2(保留外部): " + removeAllCodeFences(test2));
        // 输出: 这是普通文本\n内部内容\n结尾

        String test3 = "没有代码块";
        System.out.println("测试3: " + stripMarkdownCodeFence(test3));

        String test4 = "```javascript\nconsole.log('hello');\n```";
        System.out.println("测试4: " + stripMarkdownCodeFence(test4));
        // 输出: console.log('hello');
    }
}