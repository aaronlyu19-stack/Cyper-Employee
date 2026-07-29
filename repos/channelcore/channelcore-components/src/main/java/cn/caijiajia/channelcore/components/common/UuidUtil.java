package cn.caijiajia.channelcore.components.common;

import java.util.UUID;

/**
 * 随机字符串工具类
 *
 * @author Xia Yu
 * @date in 2024/8/21 18:57
 */
public final class UuidUtil {

    /**
     * 生成随机字符串
     *
     * @return String
     */
    public static String randomUUID() {
        return UUID.randomUUID().toString();
    }

    /**
     * 生成随机字符串
     *
     * @return String
     */
    public static String uuid() {
        return randomUUID().replace("-", "");
    }

}
