package cn.caijiajia.lendengine.service.availablelimit;

import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.lendengine.common.bo.LimitComponent;
import com.google.common.collect.Maps;
import lombok.Data;

import java.util.Date;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2018/10/30
 * @description
 */
@Data
public class LimitDetailOutput {
    /**
     * 汇总额度
     */
    private LimitComponent totalLimit;

    /**
     * 按业务类型分类额度
     */
    private Map<String, BizTypeLimit> bizTypeLimitMap;

    /**
     * 计算 BizTypeLimit 中的加总额度
     */
    public static void calcTotalLimit(BizTypeLimit limit) {
        LimitComponent totalLimit = LimitComponent.builder()
                .availableLimit(queryAvailableLimit(limit.getLightLimit()) + queryAvailableLimit(limit.getHeavyLimit()))
                .limit(queryLimit(limit.getLightLimit()) + queryLimit(limit.getHeavyLimit()))
                .build();
        limit.setTotalLimit(totalLimit);
    }

    /**
     * 比较并保存更早的时间
     *
     * @param time
     */
    public static void saveEarlierTime(BizTypeLimit limit, Date time) {
        if (limit.getOpenTime() == null) {
            limit.setOpenTime(time);
        } else {
            limit.setOpenTime(limit.getOpenTime().compareTo(time) < 0 ? limit.getOpenTime() : time);
        }
    }

    private static int queryAvailableLimit(LimitComponent limitComponent) {
        if (limitComponent == null) {
            return 0;
        }
        return limitComponent.getAvailableLimit();
    }

    private static int queryLimit(LimitComponent limitComponent) {
        if (limitComponent == null) {
            return 0;
        }
        return limitComponent.getLimit();
    }

    /**
     * 获取指定 bizTypeLimitMap，若不存在则创建新对象并返回
     *
     * @param bizType
     * @return
     */
    public BizTypeLimit queryBizTypeLimit(String bizType) {
        if (bizTypeLimitMap == null) {
            bizTypeLimitMap = Maps.newHashMap();
        }
        BizTypeLimit bizTypeLimit = bizTypeLimitMap.get(bizType);
        if (bizTypeLimit == null) {
            bizTypeLimit = BizTypeLimit.builder().bizType(bizType).build();
            bizTypeLimitMap.put(bizType, bizTypeLimit);
        }
        return bizTypeLimit;
    }
}
