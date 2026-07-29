package cn.caijiajia.lendengine.util;

import java.util.UUID;

/**
 * @Auther: houjun
 * @Date: 2018/6/5 10:19
 * @Description:
 */
public class IDUtils {


    public static String genId() {
        return UUID.randomUUID().toString();
    }
}
