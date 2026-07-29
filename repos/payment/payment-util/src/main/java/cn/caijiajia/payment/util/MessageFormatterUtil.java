package cn.caijiajia.payment.util;

import lombok.experimental.UtilityClass;
import org.slf4j.helpers.MessageFormatter;

/**
 * 消息格式化工具类
 * @version 1.0.0
 * @date 2021/11/27
 */
@UtilityClass
public class MessageFormatterUtil {

    /**
     * 格式化带有占位符的字符串
     * 类似slf4j的占位符用法，比如 pattern为"hello {}!"，后面紧跟的可变参数params为world，将填充为hello world!
     * @param pattern 拼接字符串的模板
     * @param params 模板参数
     * @return 格式化后的字符串
     */
    public String format(String pattern,Object... params){
        return MessageFormatter.arrayFormat(pattern,params).getMessage();
    }
}
