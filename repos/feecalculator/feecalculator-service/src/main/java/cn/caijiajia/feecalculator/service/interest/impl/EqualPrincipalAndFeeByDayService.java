package cn.caijiajia.feecalculator.service.interest.impl;

import cn.caijiajia.feecalculator.common.req.LendTrialReq;
import cn.caijiajia.feecalculator.common.resp.LendTrialResp;
import cn.caijiajia.feecalculator.common.util.coupon.RateUtils;
import cn.caijiajia.feecalculator.service.interest.CalculationMethod;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.caijiajia.productconfig.common.constant.CalculationMethodEnum;
import com.google.common.collect.ImmutableList;
import org.joda.time.DateTime;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;

@Component
@Deprecated
public class EqualPrincipalAndFeeByDayService implements CalculationMethod {

    @Override
    public List<LendTrialResp> getLendTrialList(LendTrialReq lendTrialReq) {
        validate(lendTrialReq);
        return getLendTrialResps(lendTrialReq);
    }

    private List<LendTrialResp> getLendTrialResps(LendTrialReq lendTrialReq) {
        BigDecimal totalFee = totalFee(lendTrialReq);
        LendTrialResp resp = new LendTrialResp();
        resp.setPrincipal(lendTrialReq.getPrincipal());
        resp.setOriginalPrincipal(lendTrialReq.getPrincipal());
        resp.setStage(1);
        Date date = new DateTime(lendTrialReq.getInitInterestDate()).plusDays(lendTrialReq.getInterestDays()).withTimeAtStartOfDay().toDate();
        resp.setRepayDay(date);
        resp.setOriginalFee(totalFee.intValue());
        resp.setFee(totalFee.intValue());
        return ImmutableList.of(resp);
    }

    private BigDecimal totalFee(LendTrialReq lendTrialReq) {
        BigDecimal dayRate = RateUtils.getDayRate(lendTrialReq.getRate());
        return roundHalfUpToInt(BigDecimal.valueOf(lendTrialReq.getPrincipal())
                .multiply(BigDecimal.valueOf(lendTrialReq.getInterestDays())).multiply(dayRate));
    }

    public static BigDecimal roundHalfUpToInt(BigDecimal totalFee) {
        return totalFee.setScale(0, RoundingMode.HALF_UP);
    }

    private static void validate(LendTrialReq lendTrialReq) {
        CjjClientPreconditions.notNull(lendTrialReq.getInitInterestDate(), "起息日不能为空");
        CjjClientPreconditions.notNull(lendTrialReq.getInterestDays(), "算息天数不能为空");
        CjjClientPreconditions.isTrue(lendTrialReq.getInterestDays() > 0,
                "算息天数必须大于0,当前%s", lendTrialReq.getInterestDays());
        CjjClientPreconditions.isTrue(lendTrialReq.getTotalStage().longValue() == 1L,
                "期数只支持一期,当前%s", lendTrialReq.getTotalStage());
    }

    @Override
    public CalculationMethodEnum fitMethodName() {
        return CalculationMethodEnum.EQUAL_PRINCIPAL_AND_FEE_BY_DAY;
    }
}
