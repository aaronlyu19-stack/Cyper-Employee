package cn.caijiajia.lendengine.service.coupon.check;

import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class PayChannelsFilterServiceImpl implements CouponUseLimitCheck {
    @Override
    public Boolean couponUseCheck(CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {

        String flashPayChannel = Objects.isNull(couponFilterReq.getFlashPay()) ? null : couponFilterReq.getFlashPay().getFlashPayChannel();
        if (Objects.isNull(useConditionsInfo) || Objects.isNull(useConditionsInfo.getDcpPayChannels()) || StringUtils.isBlank(flashPayChannel)) {
            return true;
        }
        List<String> dcpPayChannels = JSON.parseArray(JSON.toJSONString(useConditionsInfo.getDcpPayChannels()), String.class);
        if (!dcpPayChannels.contains(flashPayChannel)) {
            return false;
        }
        return true;
    }
}
