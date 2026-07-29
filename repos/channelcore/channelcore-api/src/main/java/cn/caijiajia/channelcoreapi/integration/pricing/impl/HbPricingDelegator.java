package cn.caijiajia.channelcoreapi.integration.pricing.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.convertor.PricingMapping;
import cn.caijiajia.channelcoreapi.domain.pricing.UserPricingBO;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.pricing.IPricingDelegator;
import cn.caijiajia.pricing.common.req.UserPricingGetReq;
import cn.caijiajia.pricing.common.vo.UserLevelPricingBo;
import cn.caijiajia.pricing.feignclient.PricingFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 调用Personas应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Slf4j
@Component
public class HbPricingDelegator extends BaseHbDelegator implements IPricingDelegator {

    @Autowired
    private PricingFeignClient pricingFeignClient;

    /**
     * 获取用户等级价格
     *
     * @param uid       用户ID
     * @param channel   渠道
     * @param productCd 产品代码
     * @return 用户定价信息
     */
    @Override
    public List<UserPricingBO> getUserLevelPricing(String uid, String channel, String productCd) {
        return super.apply(() -> {
            final UserPricingGetReq userPricingGetReq = UserPricingGetReq.builder()
                    .uid(uid)
                    .channel(channel)
                    .productCd(productCd)
                    .build();
            try {
            	final List<UserLevelPricingBo> userLevelPricingBos = pricingFeignClient.queryUserLevelPricing(userPricingGetReq);
                return userLevelPricingBos.stream().map(PricingMapping.INSTANCE::convertPricingBo).collect(Collectors.toList());
			} catch (Exception e) {
				log.error("调用定价接口异常",e);
				throw e;
			}
        });
    }


    @Override
    protected String callError() {
        return CallError.CALL_PRICING_ERROR.getMsg();
    }
}
