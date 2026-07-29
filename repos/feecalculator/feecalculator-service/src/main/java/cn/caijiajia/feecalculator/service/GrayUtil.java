package cn.caijiajia.feecalculator.service;

import org.apache.commons.collections.CollectionUtils;

import java.util.List;

/**
 * desc: 灰度统一判断
 *
 * @author 1+7
 * @date 2025/8/29 3:06 PM
 */
public class GrayUtil {


    /**
     * 灰度判断
     * grayUidConfigList
     * - 不配表示全关
     * - 配空表示全开
     *
     * @param uid           用户id
     * @param grayUidConfigList   前缀规则列表
     * @return 是否灰度中
     */
    public static boolean prefixGrayByUid(String uid, List<String> grayUidConfigList) {
        if (grayUidConfigList == null) {
            return false;
        }
        if (CollectionUtils.isEmpty(grayUidConfigList)) {
            return true;
        }
        return grayUidConfigList.stream().anyMatch(uid::startsWith);
    }
}
