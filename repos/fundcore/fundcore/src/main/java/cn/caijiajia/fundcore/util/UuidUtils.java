package cn.caijiajia.fundcore.util;

import java.util.UUID;

/**
 * 获取Uuid工具类
 *
 * @Author wangjingyuan
 * @Date 2019-06-22 15:45
 * @Version 1.0
 **/
public abstract class UuidUtils {

    public static String getUuid() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }

}
