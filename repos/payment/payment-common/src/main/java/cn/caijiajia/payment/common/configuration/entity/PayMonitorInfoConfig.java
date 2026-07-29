package cn.caijiajia.payment.common.configuration.entity;

import com.google.common.collect.Sets;
import lombok.Data;

import java.util.Set;

/**
 * @author liMingLiang
 * @date 2019/9/25
 */
@Data
public class PayMonitorInfoConfig {

    /**
     * 业务正常描述集合
     */
    Set<String> normalMessageSet;

    /**
     * 业务异常描述集合
     */
    Set<String> bizFailMessageSet;

    /**
     * 业务异常描述集合「用于like匹配」
     */
    Set<String> bizFailMessageSetForLike;

    public static Set<String> fetchNormalMessageSet(PayMonitorInfoConfig config) {
        if (config == null || config.normalMessageSet == null) {
            return Sets.newHashSet();
        }
        return config.normalMessageSet;
    }

    public static Set<String> fetchBizFailMessageSet(PayMonitorInfoConfig config) {
        if (config == null || config.bizFailMessageSet == null) {
            return Sets.newHashSet();
        }
        return config.bizFailMessageSet;
    }

    public static Set<String> fetchBizFailMessageSetForLike(PayMonitorInfoConfig config) {
        if (config == null || config.bizFailMessageSetForLike == null) {
            return Sets.newHashSet();
        }
        return config.bizFailMessageSetForLike;
    }
}
