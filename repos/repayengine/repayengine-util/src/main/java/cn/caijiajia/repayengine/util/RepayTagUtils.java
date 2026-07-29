package cn.caijiajia.repayengine.util;

import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;

/**
 * 将还款请求标签处理工具类
 *
 * @author liMingLiang
 * @date 2018/12/26
 */
public class RepayTagUtils {
    /**
     * 将还款请求标签字符串解析为「标签」列表
     */
    public static List<String> parse(String tagStr) {
        List<String> tagList = Lists.newArrayList();
        List<String> rawList = Lists.newArrayList();
        if (StringUtils.isNotBlank(tagStr)) {
            rawList = Arrays.asList(StringUtils.split(tagStr, ','));
        }
        for (String rawTag : rawList) {
            String tag = StringUtils.trimToNull(rawTag);
            if (tag != null) {
                tagList.add(tag);
            }
        }
        return tagList;
    }
}
