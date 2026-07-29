package cn.caijiajia.lendengine.service.coupon.check;

import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.constant.CouponConstants;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @author shijiahui
 */
@Service
public class SupportChannelsFilterServiceImpl implements CouponUseLimitCheck {
    @Override
    public Boolean couponUseCheck(CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {

        String flashPayMerchant = Objects.isNull(couponFilterReq.getFlashPay()) ? null : couponFilterReq.getFlashPay().getFlashPayMerchant();
        if (Objects.isNull(useConditionsInfo) || Objects.isNull(useConditionsInfo.getDcpSupportMerchants()) || StringUtils.isBlank(flashPayMerchant)) {
            return true;
        }
        List<String> dcpSupportMerchants = JSON.parseArray(JSON.toJSONString(useConditionsInfo.getDcpSupportMerchants()), String.class);
        if (dcpSupportMerchants.contains(CouponConstants.DCP_SUPPORT_MERCHANT_ALL) || dcpSupportMerchants.contains(flashPayMerchant)) {
            return true;
        } else {
            return false;
        }

    }
}
