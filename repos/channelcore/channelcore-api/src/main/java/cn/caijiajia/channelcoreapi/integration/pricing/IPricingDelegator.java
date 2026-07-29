package cn.caijiajia.channelcoreapi.integration.pricing;

import cn.caijiajia.channelcoreapi.domain.pricing.UserPricingBO;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

import java.util.List;

/**
 * <pre>
 * 调用PaymentEngine应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
public interface IPricingDelegator extends IDelegator {


    /**
     * 获取用户等级价格
     *
     * @param uid       用户ID
     * @param channel   渠道
     * @param productCd 产品代码
     * @return 用户定价信息
     */
    List<UserPricingBO> getUserLevelPricing(String uid, String channel, String productCd);
}
