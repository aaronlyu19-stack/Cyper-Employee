package cn.caijiajia.channelcoreapi.integration.pricing.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.convertor.PricingMapping;
import cn.caijiajia.channelcoreapi.domain.pricing.UserPricingBO;
import cn.caijiajia.channelcoreapi.integration.BaseZhxDelegator;
import cn.caijiajia.channelcoreapi.integration.pricing.IPricingDelegator;
import cn.caijiajia.pricing.common.req.UserPricingGetReq;
import cn.caijiajia.pricing.common.vo.UserLevelPricingBo;
import cn.caijiajia.pricing.feignclient.PricingFeignClient;

@Component
public class ZhxPricingDelegator extends BaseZhxDelegator implements IPricingDelegator{
	@Autowired
    private PricingFeignClient pricingFeignClient;
	
	@Override
	public List<UserPricingBO> getUserLevelPricing(String uid, String channel, String productCd) {
		return super.apply(() -> {
            final UserPricingGetReq userPricingGetReq = UserPricingGetReq.builder()
                    .uid(uid)
                    .channel(channel)
                    .productCd(productCd)
                    .build();
            final List<UserLevelPricingBo> userLevelPricingBos = pricingFeignClient.queryUserLevelPricing(userPricingGetReq);
            return userLevelPricingBos.stream().map(PricingMapping.INSTANCE::convertPricingBo).collect(Collectors.toList());
        });
	}

	@Override
	protected String callError() {
		return CallError.CALL_PRICING_ERROR.getMsg();
	}

}
