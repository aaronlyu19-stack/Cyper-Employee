package cn.caijiajia.feecalculator.service.v2.coupon;

import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorUtils;
import cn.caijiajia.fundconfig.common.constant.calfeeconfig.BalanceComponentEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @author yinjiaqi
 * @Date 2020/5/18 16:54
 */
@Service
@Slf4j
public class CouponServiceV2 {

    // 默认优惠券可减免成分
    public static final List<BalanceComponentEnum> DEFAULT_COUPON_EFFECTIVE_BALANCE = Lists.newArrayList(BalanceComponentEnum.FEE, BalanceComponentEnum.WARRANTY_FEE);

    @Autowired
    private LendCouponMethodFactory lendCouponMethodFactory;

    public List<TrialStagePlan> calcTrialStagePlansAndCoupon(List<TrialStagePlan> trialStagePlans, LoanTrialBo loanTrialBo) {
        Coupon coupon = loanTrialBo.getCoupon();
        if (coupon == null) {
            return trialStagePlans;
        }
        LendCouponService lendCouponService = lendCouponMethodFactory.getLendCouponService(coupon.getCouponTypeEnum());
        if (lendCouponService == null) {
            log.warn("错误的优惠券类型:{}", coupon);
            return trialStagePlans;
        }
        boolean ignoreFundConfig = isIgnoreFundConfig(coupon);
        // 需要校验，且资金配置中心无对应可减免成分，则直接返回
        if ((!ignoreFundConfig) && (loanTrialBo.getLendRule() != null && CollectionUtils.isEmpty(LendCouponService.getBalanceComponentEnums(coupon, loanTrialBo.getLendRule())))) {
            String ext = String.format("couponType:%s", coupon.getCouponTypeEnum().name());
            LogMonitorUtils.logMonitor(LogMonitorKeyEnum.LOAN_TRIAL_COUPON, ext, loanTrialBo);
            return trialStagePlans;
        }
        // 历史兼容，无资方信息时，默认允许使用优惠券
        if (loanTrialBo.getLendRule() == null) {
            setDefaultCouponConfig(loanTrialBo);
        }
        return lendCouponService.trialStagePlansAndCoupon(trialStagePlans, loanTrialBo);
    }

    /**
     * 忽略资金配置中心校验
     * @param coupon
     * @return
     */
    private boolean isIgnoreFundConfig(Coupon coupon) {
        CjjClientPreconditions.checkNotNull(coupon);
        return CouponTypeEnum.TRADE_FULL_MINUS == coupon.getCouponTypeEnum();
    }

    private void setDefaultCouponConfig(LoanTrialBo loanTrialBo) {
        Map<String, List<BalanceComponentEnum>> effectiveBalanceMap = Maps.newHashMap();
        effectiveBalanceMap.put(loanTrialBo.getCoupon().getCouponTypeEnum().name(), DEFAULT_COUPON_EFFECTIVE_BALANCE);
        loanTrialBo.setLendRule(LendRule.builder()
                .effectiveBalanceMap(effectiveBalanceMap)
                .build());
    }
}
