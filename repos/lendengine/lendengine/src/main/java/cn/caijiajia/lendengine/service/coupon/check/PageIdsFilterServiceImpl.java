package cn.caijiajia.lendengine.service.coupon.check;

import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 订单商品所属页面id校验
 */
@Service
public class PageIdsFilterServiceImpl implements CouponUseLimitCheck {
    @Override
    public Boolean couponUseCheck(CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {

        List<String> pageIds = Objects.isNull(couponFilterReq.getEnJoyPay()) ? null : couponFilterReq.getEnJoyPay().getPageIds();
        if (CollectionUtils.isEmpty(pageIds)) {
            return false;
        }
        if (Objects.isNull(useConditionsInfo) || Objects.isNull(useConditionsInfo.getPageId())) {
            return true;
        }
        List<String> pageIdList = useConditionsInfo.getPageId();
        if (CollectionUtils.isEmpty(pageIdList)) {
            return true;
        }
        // 如果订单id中包含有限制条件中不存在的pageId则不能用券
        for (String pageId : pageIds) {
            if (!pageIdList.contains(pageId)) {
                return false;
            }
        }
        return true;
    }
}
