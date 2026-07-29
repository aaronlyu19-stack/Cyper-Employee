package cn.caijiajia.loancore.common.util;

import java.util.UUID;

/**
 * <pre>
 * UUID工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/22
 */
public class SimpleUUIDUtils {

    public static String generator() {
        return UUID.randomUUID().toString().replace("-", "");
    }

}
