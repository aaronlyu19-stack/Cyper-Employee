package cn.caijiajia.channelcore.service.util;

import java.util.UUID;

/**
 * @author xun.wang
 * @description UuidUtil
 * @date 2020/7/16 9:58 上午
 */
public final class UuidUtil {

    public static String randomUUID(){
        return UUID.randomUUID().toString();
    }
    public static String uuid(){
        return randomUUID().replace("-","");
    }

}
