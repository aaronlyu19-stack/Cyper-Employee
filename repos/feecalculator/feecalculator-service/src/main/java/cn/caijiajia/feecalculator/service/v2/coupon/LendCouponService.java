package cn.caijiajia.feecalculator.service.v2.coupon;

import cn.caijiajia.feecalculator.common.constant.OrderedItemEnum;
import cn.caijiajia.feecalculator.common.v2.bo.CouponUseConditions;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.fundconfig.common.constant.calfeeconfig.BalanceComponentEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.caijiajia.productconfig.common.bo.Coupon;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang.BooleanUtils;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author yinjiaqi
 * @Date 2021/1/7 17:18
 */
@Service
public interface LendCouponService {

    List<TrialStagePlan> trialStagePlansAndCoupon(List<TrialStagePlan> trialStagePlans, LoanTrialBo loanTrialBo);

    static CouponUseConditions transferUserConditions(String useConditions){
        CjjClientPreconditions.notBlank(useConditions);
        JSONArray jsonArray = JSONArray.parseArray(useConditions);
        // 非数组，实际只会有一个对象
        JSONObject jsonObject = jsonArray.getJSONObject(0);
        CouponUseConditions couponUseConditions = JSONObject.parseObject(jsonObject.toJSONString(), CouponUseConditions.class);
        JSONObject paymentSet = jsonObject.getJSONObject("paymentSet");
        if (paymentSet != null) {
            couponUseConditions.setRebate(paymentSet.getBoolean("rebate"));
            couponUseConditions.setEffectiveComponentList(paymentSet.getObject("effectiveComponentList", List.class));
        }
        return couponUseConditions;
    }

    default Map<Integer, TrialStagePlan> transformMap(List<TrialStagePlan> trialStagePlans) {
        return trialStagePlans.stream().collect(Collectors.toMap(TrialStagePlan::getStageNo, Function.identity()));
    }

    static List<BalanceComponentEnum> getBalanceComponentEnums(Coupon coupon,LendRule lendRule) {
        CjjClientPreconditions.checkNotNull(coupon);
        CjjClientPreconditions.checkNotNull(lendRule);

        CouponUseConditions couponUseConditions = transferUserConditions(coupon.getUseConditions());
        if (BooleanUtils.isTrue(couponUseConditions.getRebate())) {
            CjjClientPreconditions.checkNotNull(couponUseConditions.getEffectiveComponentList());
            return couponUseConditions.getEffectiveComponentList().stream().map(str->{
                // 兼容成分命名问题，利息成分统一为"FEE"
                if (str.equals(OrderedItemEnum.INTEREST.name())) {
                    str = BalanceComponentEnum.FEE.name();
                }
                return BalanceComponentEnum.valueOf(str);
            }).collect(Collectors.toList());
        }

        Map<String, List<BalanceComponentEnum>> effectiveBalanceMap = lendRule.getEffectiveBalanceMap();
        if (effectiveBalanceMap == null) {
            return Lists.newArrayList();
        }
        return effectiveBalanceMap.get(coupon.getCouponTypeEnum().name());
    }

}
