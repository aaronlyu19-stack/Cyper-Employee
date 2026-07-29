package cn.caijiajia.lendengine.service.lend.v4.service.probizblock;

import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;

/**
 * 补件项校验
 *
 * @author 付晓飞
 * @date 2023/5/5 6:48 下午
 */
public interface SupplementChecker {

    /**
     * 补件项枚举
     *
     * @return
     */
    BlockSupplementInfoType supplement();

    /**
     * 校验
     *
     * @param uid 用户id
     * @return
     */
    boolean needSupplement(String uid);

}
