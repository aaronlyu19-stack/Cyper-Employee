package cn.caijiajia.channelcore.service.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * 灰度工具类
 *
 * @author yuyizhao
 */
@Slf4j
public class GrayUtil {

    /**
     * uid灰度规则1
     */
    public static boolean gray(List<String> uidPrefixs, String uid) {
        if (CollectionUtils.isEmpty(uidPrefixs) || StringUtils.isBlank(uid)) {
            return true;
        }
        return uidPrefixs.stream().anyMatch(uid::startsWith);
    }

    /**
     * uid灰度规则2
     */
    public static boolean grayV2(List<String> uidPrefixs, String uid) {
        if (CollectionUtils.isEmpty(uidPrefixs)) {
            return true;
        }
        if (StringUtils.isBlank(uid)) {
            return false;
        }
        return uidPrefixs.stream().anyMatch(uid::startsWith);
    }

    /**
     * 是否采样
     * @param probability 分布概率
     * @param weight 权重总数
     * @return
     */
    public static boolean hitSample(int probability, int weight) {
        try {
            //在总权重中抽取随机样本
            int random = (int) Math.floor(Math.random() * weight);
            return random <= probability;
        } catch (Exception e) {
            log.error("hitSample error", e);
            return false;
        }
    }
}
