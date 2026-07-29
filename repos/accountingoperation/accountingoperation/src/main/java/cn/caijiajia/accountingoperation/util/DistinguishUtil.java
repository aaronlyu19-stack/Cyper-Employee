package cn.caijiajia.accountingoperation.util;

import lombok.extern.slf4j.Slf4j;

/**
 * date 2019/7/8
 * time 下午1:59
 *
 * @author lilongsheng
 */
@Slf4j
public class DistinguishUtil {

    public static boolean isZhiheWithUid(String uid) {
        return uid.startsWith("jxd");
    }
}
