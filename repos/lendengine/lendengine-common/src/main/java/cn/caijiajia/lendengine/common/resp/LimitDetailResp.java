package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.lendengine.common.bo.LimitComponent;
import lombok.*;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2018/10/26
 * @description 用户各业务类型额度详情汇总
 */
@EqualsAndHashCode(callSuper = false)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LimitDetailResp extends LendengineBaseResp {
    /**
     * 汇总额度「不为空」
     */
    private LimitComponent totalLimit;

    /**
     * 按业务类型分类额度「可能 Null」
     */
    private Map<String, BizTypeLimit> bizTypeLimitMap;


    /**
     * Null Safety
     * 获取已用额度
     *
     * @param limitComponent
     * @return
     */
    public static int queryUsedLimit(LimitComponent limitComponent) {
        if (limitComponent == null || limitComponent.getLimit() == null || limitComponent.getAvailableLimit() == null) {
            return 0;
        }
        return Math.max(limitComponent.getLimit() - limitComponent.getAvailableLimit(), 0);
    }

    /**
     * Null Safety
     * 获取指定业务类型的额度信息，无该业务账户则返回额度为0的账户
     *
     * @param limitDetailResp
     * @param bizType
     * @return
     */
    public static BizTypeLimit getBizTypeLimit(LimitDetailResp limitDetailResp, String bizType) {
        if (limitDetailResp == null || limitDetailResp.getBizTypeLimitMap() == null || limitDetailResp.getBizTypeLimitMap().get(bizType) == null) {
            return initBizTypeLimit(bizType);
        }
        BizTypeLimit bizTypeLimit = limitDetailResp.getBizTypeLimitMap().get(bizType);
        if (bizTypeLimit.getHeavyLimit() == null) {
            bizTypeLimit.setHeavyLimit(initLimitComponent());
        }
        if (bizTypeLimit.getLightLimit() == null) {
            bizTypeLimit.setLightLimit(initLimitComponent());
        }
        return bizTypeLimit;
    }

    private static BizTypeLimit initBizTypeLimit(String bizType) {
        return BizTypeLimit.builder()
                .bizType(bizType)
                .heavyLimit(initLimitComponent())
                .lightLimit(initLimitComponent())
                .totalLimit(initLimitComponent())
                .build();
    }

    private static LimitComponent initLimitComponent() {
        return LimitComponent.builder().availableLimit(0).limit(0).build();
    }
}
