package cn.caijiajia.lendengine.lendapply.service.route.selectbank;

import cn.caijiajia.lendengine.bo.Account;
import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.service.route.selectbank.base.SelectBankCommonService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountIntegrationGatherReq;
import cn.caijiajia.lendengine.service.route.bo.LendRouteInput;
import cn.caijiajia.loanutil.bo.CardBo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class SelectBankEcomPayService extends SelectBankCommonService {

    @Override
    protected LendRouteInput assembleLendRouteInput(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();

        UserAccountIntegrationGatherReq req = UserAccountIntegrationGatherReq.builder()
                .uid(input.getUid())
                .userAccType(lendRecordDataBo.getUserAccType())
                .accountType(account.getAccountType())
                .productCd(account.getProductCd())
                .lendSource(input.getLendSource())
                .build();

        Optional<CardBo> lendCard = bizFlowBizPojoGetter.lendCard(input, lendApplyBo);
        Optional<Coupon> coupon = bizFlowBizPojoGetter.coupon(input, lendApplyBo);
        UserInfo userInfo = lendBizCacheProxyService.safetyUserInfoFromPersonas(input.getBizSerial(), input.getUid(), null);
        Account accountIntegration = lendBizCacheProxyService.safetyAccountIntegration(input.getBizSerial(), req, null);

        return LendRouteInput.builder()
                .account(accountIntegration)
                .businessType(account.getBizType().toString())
                .lendCard(lendCard.orElse(null))
                .lendAmount(BizFlowFieldGetter.lendAmount(input, lendApplyBo))
                .userInfo(userInfo)
                .stage(BizFlowFieldGetter.stage(input, lendApplyBo))
                .couponType(coupon.map(Coupon::getCouponType).map(Enum::name).orElse(null))
                .lendSource(lendApplyBo.getLendSource())
                .couponId(input.getCouponId())
                .lendAccountType(null)
                .extField(lendApplyBo.getExtField())
                .bizTypeTag(input.getBizTypeTag())
                .bizSerial(input.getBizSerial())
                .product(Objects.requireNonNull(account.getProduct()).name())
                .applyTime(lendApplyBo.fetchTime().getApplyTime())
                .build();

    }

}
