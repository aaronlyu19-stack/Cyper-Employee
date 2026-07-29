package cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter;

import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.loanutil.bo.CardBo;
import com.google.common.base.Preconditions;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author limingliang
 */
@Service
public class BizFlowBizPojoGetter {

    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Autowired
    private AssetAccountClient assetAccountClient;

    public Optional<Coupon> coupon(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        String couponId = input.getCouponId();
        if (StringUtils.isBlank(couponId)) {
            return Optional.empty();
        }
        Coupon coupon = lendBizCacheProxyService.safetyCoupon(input.getBizSerial(), couponId, null);
        return Optional.of(coupon);
    }

    /**
     * 获取正常的优惠券「排除掉『交易满减券』」
     */
    public Optional<Coupon> notSpecialCoupon(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        Optional<Coupon> couponOptional = coupon(input, lendApplyBo);
        if (!couponOptional.isPresent()) {
            return Optional.empty();
        }

        Coupon coupon = couponOptional.get();

        if (LendUtils.isTradeFullMinusCoupon(coupon.getCouponType())) {
            return Optional.empty();
        }
        return couponOptional;
    }

    public CardBo safetyLendCard(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        return lendCard(input, lendApplyBo).orElseThrow(() -> ExceptionUtils.newClientException(ErrorRspCode.CARD_NOT_FOUND, "lendCard"));
    }

    public Optional<CardBo> lendCard(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        String lendCardId = lendApplyBo.fetchLendRecordDataBo().getLendCardId();
        if (StringUtils.isBlank(lendCardId)) {
            return Optional.empty();
        }
        CardBo lendCard = lendBizCacheProxyService.safetyLendCard(input.getBizSerial(), lendCardId, null);
        return Optional.of(lendCard);
    }

    public Optional<CardBo> repayCard(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        String repayCardId = lendApplyBo.fetchLendRecordDataBo().getRepayCardId();
        if (StringUtils.isBlank(repayCardId)) {
            return Optional.empty();
        }
        CardBo lendCard = lendBizCacheProxyService.safetyRepayCard(input.getBizSerial(), repayCardId, null);
        return Optional.of(lendCard);
    }

    public String accountTypeForLimitAccount(String productCd, String lendSource) {
        return assetAccountClient.queryAssetAccount(
                Preconditions.checkNotNull(productCd),
                LendSourceService.getChannel(lendSource)
        );
    }
}
