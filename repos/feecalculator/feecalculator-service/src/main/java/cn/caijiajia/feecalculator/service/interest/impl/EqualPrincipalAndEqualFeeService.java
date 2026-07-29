package cn.caijiajia.feecalculator.service.interest.impl;

import cn.caijiajia.feecalculator.common.req.LendTrialReq;
import cn.caijiajia.feecalculator.common.resp.LendTrialResp;
import cn.caijiajia.feecalculator.common.util.coupon.RateUtils;
import cn.caijiajia.feecalculator.service.interest.CalculationMethod;
import cn.caijiajia.productconfig.common.constant.CalculationMethodEnum;
import cn.caijiajia.productconfig.common.constant.RateType;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Created by wangzhiwei on 17/9/8.
 */
@Slf4j
@Service
@Deprecated
public class EqualPrincipalAndEqualFeeService implements CalculationMethod {

    private Map<Integer, BigDecimal> getPerMonthInterest(Integer invest, Map<RateType, BigDecimal> rate, int totalmonth) {
        Map<Integer, BigDecimal> map = Maps.newHashMap();
        BigDecimal monthRate = RateUtils.getRate(rate);
        for (int i = 1; i < totalmonth + 1; i++) {
            map.put(i, new BigDecimal(invest).multiply(monthRate));
        }
        map.put(totalmonth, (new BigDecimal(invest)
                .multiply(monthRate)
                .multiply(new BigDecimal(totalmonth)))
                .setScale(0, BigDecimal.ROUND_HALF_UP)
                .subtract(((new BigDecimal(invest))
                        .multiply(monthRate))
                        .setScale(0, BigDecimal.ROUND_HALF_UP)
                        .multiply(new BigDecimal(totalmonth - 1))));
        return map;
    }

    private Map<Integer, BigDecimal> getPerMonthPrincipal(Integer invest, int totalmonth) {
        Map<Integer, BigDecimal> map = Maps.newHashMap();
        for (int i = 1; i < totalmonth + 1; i++) {
            map.put(i, new BigDecimal(invest).divide(new BigDecimal(totalmonth), 0, BigDecimal.ROUND_DOWN));
        }
        getLastInvest(map, invest);
        return map;
    }

    private void getLastInvest(Map<Integer, BigDecimal> map, Integer invest) {
        BigDecimal amount = new BigDecimal(0);
        BigDecimal principal = new BigDecimal(invest);
        for (int i = 1; i < map.size(); i++) {
            amount = amount.add(map.get(i));
        }
        map.put(map.size(), principal.subtract(amount));
    }


    @Override
    public List<LendTrialResp> getLendTrialList(LendTrialReq lendTrialReq) {
        List<LendTrialResp> lendTrialResps = Lists.newArrayList();
        DateTime dateTime = lendTrialReq.getLendDate() == null ? DateTime.now() : new DateTime(lendTrialReq.getLendDate());
        Map<Integer, BigDecimal> interestMap = getPerMonthInterest(lendTrialReq.getPrincipal(), lendTrialReq.getRate(), lendTrialReq.getTotalStage());
        Map<Integer, BigDecimal> principleMap = getPerMonthPrincipal(lendTrialReq.getPrincipal(), lendTrialReq.getTotalStage());
        for (int i = 1; i < lendTrialReq.getTotalStage() + 1; i++) {
            Date repayDate = dateTime.plusMonths(i).minusDays(1).toDate();

            LendTrialResp lendTrialResp = new LendTrialResp();
            lendTrialResp.setPrincipal(principleMap.get(i).setScale(0, BigDecimal.ROUND_HALF_UP).intValue());
            Integer originalFee = interestMap.get(i).setScale(0, BigDecimal.ROUND_HALF_UP).intValue();
            lendTrialResp.setFee(originalFee);
            // 扣除卡券优惠之前的利息
            lendTrialResp.setOriginalFee(originalFee);
            lendTrialResp.setTotalAmt(principleMap.get(i).add(interestMap.get(i)).setScale(0, BigDecimal.ROUND_HALF_UP).intValue());
            lendTrialResp.setStage(i);
            lendTrialResp.setRepayDay(repayDate);
            lendTrialResps.add(lendTrialResp);
        }

        return lendTrialResps;
    }

    @Override
    public CalculationMethodEnum fitMethodName() {
        return CalculationMethodEnum.EQUAL_PRINCIPAL_AND_EQUAL_FEE;
    }

}
