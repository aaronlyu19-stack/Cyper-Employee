package cn.caijiajia.lendengine.service.coupon;

import cn.caijiajia.lendengine.common.constant.UseCouponBusinessTypeEnum;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.pricing.common.req.UserPricingMultiGetReq;
import cn.caijiajia.pricing.common.vo.StagePricingBo;
import cn.caijiajia.pricing.common.vo.UserLevelPricingBo;
import cn.caijiajia.pricing.feignclient.PricingFeignClient;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @author 黄昊
 * @date 2024/6/18 4:23 PM
 */
@Service
public class UniversalHandleService {


    private static final String ANNUAL_FEE_RATE = "annualFeeRate";

    @Autowired
    private PricingFeignClient pricingFeignClient;

    /**
     * 获取用户定价
     *
     * @param uid
     * @param bizType
     * @param businessType
     * @param stage
     * @return
     */
    public Double getUserPricing(String uid, String bizType, String businessType, Integer stage) {
        List<UserLevelPricingBo> userLevelPricingBoList = pricingFeignClient.syntheticQueryUserLevelPricing(UserPricingMultiGetReq.builder().businessType(businessType).uid(uid).build());
        StagePricingBo stagePricingInfo = null;
        if (CollectionUtils.isEmpty(userLevelPricingBoList)) {
            return null;
        }
        // 类型兼容映射转换 STORE_PAY = ECOM_PAY
        if (UseCouponBusinessTypeEnum.STORE_PAY.name().equals(bizType)) {
            bizType = UseCouponBusinessTypeEnum.ECOM_PAY.name();
        }
        List<StagePricingBo> stagePricingBos = Lists.newArrayList();
        for (UserLevelPricingBo userLevelPricingBo : userLevelPricingBoList) {
            if (userLevelPricingBo.getProductCd().equals(bizType)) {
                stagePricingBos = userLevelPricingBo.getStagePricingBoList();
                break;
            }
        }
        if (CollectionUtils.isEmpty(stagePricingBos)) {
            return null;
        }
        for (StagePricingBo stagePricingBo : stagePricingBos) {
            if (stagePricingBo.getStageNo().equals(stage.toString()) && stagePricingBo.getFeeType().equals(ANNUAL_FEE_RATE)) {
                stagePricingInfo = stagePricingBo;
                break;
            }
        }
        if (Objects.isNull(stagePricingInfo)) {
            return null;
        }
        // 系统用户定价
        return LEUtils.multiply(String.valueOf(stagePricingInfo.getFeeValue()), String.valueOf(100));
    }

}
