package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.coupon.common.constants.CouponStatus;
import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.input.CouponPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleOutputLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.lendapply.util.LeBizUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import com.google.common.collect.Sets;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 优惠券
 * 适用流程：闪付、电商
 *
 * @author liMingLiang
 */
@Service
public class CouponDefender extends AbstractSimpleOutputLendApplyDefenderForLendCommitService<CouponPredicateInput> {

    private static final Set<String> DISABLED_STATUS_SET = Sets.newHashSet(
            CouponStatus.USED.name(),
            CouponStatus.EXPIRED.name(),
            CouponStatus.LOCKED.name(),
            CouponStatus.DISABLED.name()
    );
    private final String API_PREFIX = "API_";

    @Override
    public CouponPredicateInput assemblePredicateInput(LendApplyCommitContext context) {
        CouponPredicateInput input = new CouponPredicateInput();
        assembleCommonForInput(context, input);
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        input.setCouponId(context.getInput().getCouponId());
        Coupon coupon = Optional.ofNullable(input.getCouponId()).map(couponId ->
                lendBizCacheProxyService.safetyCoupon(commonInput.getBizSerial(), couponId, null)).orElse(null);
        input.setCoupon(coupon);
        return input;
    }

    @Override
    @SuppressWarnings("java:S2259")
    public SimpleLendApplyPredicateOutput verify(CouponPredicateInput input) {
        if (StringUtils.isBlank(input.getCouponId())) {
            return buildPredicateOutputForPass();
        }

        Coupon coupon = input.getCoupon();
        if (coupon == null) {
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.COUPON_CAN_NOT_USED);
        }
        String status = coupon.getStatus();
        if (StringUtils.isBlank(status) || DISABLED_STATUS_SET.contains(status)) {
            throw ExceptionUtils.newClientException(ErrorRspCode.COUPON_CAN_NOT_USED);
        }
        if (coupon.getCouponType() == CouponType.TRADE_FULL_MINUS && !LeBizUtils.isDcp(input.getCommonInput().getBizType())) {
            throw ExceptionUtils.newClientException(ErrorRspCode.COUPON_CAN_NOT_USE_WITH_REASON, "仅DCP支持交易满减券");
        }
        if (BizTypeCode.isApiAsset(input.getCommonInput().getBizType())) {
            String lendSource = LendSourceService.transferToAlias(input.getCommonInput().getLendSource());
            if (StringUtils.isBlank(coupon.getApplyToApp()) || !(coupon.getApplyToApp().contains(lendSource.replace(API_PREFIX, ""))
                    || coupon.getApplyToApp().contains(lendSource.replace(API_PREFIX, "").toLowerCase()))) {
                throw ExceptionUtils.newClientException(ErrorRspCode.COUPON_CAN_NOT_USE_WITH_REASON, "优惠券适用渠道不支持当前渠道");
            }
        }
        return buildPredicateOutputForPass();
    }
}
