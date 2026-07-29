package cn.caijiajia.feecalculator.common.util;

import cn.caijiajia.feecalculator.common.v2.bo.CalcTrialPlanBo;
import cn.caijiajia.feecalculator.common.v2.bo.TrialPlanDetail;
import cn.caijiajia.feecalculator.service.v2.method.impl.EqualPrincipalAndInterestService;
import com.google.common.collect.Maps;
import org.assertj.core.util.Lists;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.caijiajia.feecalculator.common.util.FunctionTools.aprToIRR;
import static cn.caijiajia.feecalculator.common.util.FunctionTools.calcIRR;

public class FunctionToolsTest {

    @Test
    public void calcIRRByDayLoop() {
        EqualPrincipalAndInterestService equalPrincipalAndInterestService = new EqualPrincipalAndInterestService();
        int principal = 10000;
        Date lendDate = DateUtil.conver2Date("20220227");
        CalcTrialPlanBo calcTrialPlanBo = CalcTrialPlanBo.builder()
                .stage(3)
                .principal(principal)
                .lendDate(lendDate)
                .annualFeeRate(BigDecimal.valueOf(0.2999))
                .build();
        List<TrialPlanDetail>  trialPlanDetails = equalPrincipalAndInterestService.trialPlans(calcTrialPlanBo);
        Map<Date, Integer> map = trialPlanDetails.stream().collect(Collectors.toMap(TrialPlanDetail::getRepaymentDate, TrialPlanDetail::getAmount));

        BigDecimal bigDecimal = FunctionTools.calcIRRByDay(principal, lendDate, map);
        System.out.println(bigDecimal);
    }

    @Test
    public void calcIRRByDay() {
        Map<Date, Integer> map = Maps.newHashMap();
        map.put(DateUtil.conver2Date("20220101"), 94943);
        map.put(DateUtil.conver2Date("20220201"), 94943);
        map.put(DateUtil.conver2Date("20220301"), 94943);
        map.put(DateUtil.conver2Date("20220401"), 94943);
        map.put(DateUtil.conver2Date("20220501"), 94943);
        map.put(DateUtil.conver2Date("20220601"), 94943);
        map.put(DateUtil.conver2Date("20220701"), 94943);
        map.put(DateUtil.conver2Date("20220801"), 94943);
        map.put(DateUtil.conver2Date("20220901"), 94943);
        map.put(DateUtil.conver2Date("20221001"), 94943);
        map.put(DateUtil.conver2Date("20221101"), 94943);
        map.put(DateUtil.conver2Date("20221201"), 89626);

        BigDecimal bigDecimal = FunctionTools.calcIRRByDay(1000000, DateUtil.conver2Date("20211201"), map);// 0.234449476354260
        System.out.println(bigDecimal);
    }

    // 等额本金方法
    @Test
    public void equalPrincipal(){
        BigDecimal principal = BigDecimal.valueOf(10000);
        BigDecimal annualFeeRate = BigDecimal.valueOf(0.273);
        int stage = 12;

        BigDecimal monthRate = annualFeeRate.divide( BigDecimal.valueOf(12),5,BigDecimal.ROUND_HALF_UP);
        BigDecimal perPrincipal = principal.divide(BigDecimal.valueOf(stage),  5,BigDecimal.ROUND_HALF_UP);
        BigDecimal leftPrincipal = principal;
        Map<Integer, BigDecimal> perFeeMap = Maps.newHashMap();
        Map<Integer, BigDecimal> perAmountMap = Maps.newHashMap();
        for (int i = 1; i <= 12; i++) {
            BigDecimal fee = leftPrincipal.multiply(monthRate);
            leftPrincipal = leftPrincipal.subtract(perPrincipal);
            BigDecimal perAmount = perPrincipal.add(fee);
            perFeeMap.put(i, fee);
            perAmountMap.put(i, perAmount);
            System.out.println(String.format("【第 %s 期】本金:%s , 利息:%s ， 总金额：%s ", i, perPrincipal, fee, perAmount));
        }
        int sumFee = perFeeMap.entrySet().stream().mapToInt(s -> s.getValue().intValue()).sum();
        int sumAmount = perAmountMap.entrySet().stream().mapToInt(s -> s.getValue().intValue()).sum();
        System.out.println(String.format("【总收取利息】:%s,【总收取金额】：%s", sumFee, sumAmount));
    }

    public static BigDecimal aprToIRRNew(BigDecimal apr, int stage) {
        // 模拟借款本金，尽可能大已提高精度，不可用Integer.MAX_VALUE
        final Integer pv = 210000000;
        List<Integer> amountList = Lists.newArrayList();
        for (int i = 1; i <= stage; i++) {
            BigDecimal preInterest = new BigDecimalBuilder(pv).multiply(apr).divide(12).valueof();
            BigDecimal prePrincipal = new BigDecimalBuilder(pv)
                    .divide(stage).valueof();
            amountList.add(preInterest.add(prePrincipal).intValue());
        }
        return calcIRR(pv, amountList);
    }

    @Test
    public void aprToIRRTest(){
        System.out.println("1期:" + aprToIRR(BigDecimal.valueOf(0.154),1));
        System.out.println("3期:" + aprToIRR(BigDecimal.valueOf(0.154),3));
        System.out.println("6期:" + aprToIRR(BigDecimal.valueOf(0.154),6));
        System.out.println("9期:" + aprToIRR(BigDecimal.valueOf(0.154),9));
        System.out.println("12期:" + aprToIRR(BigDecimal.valueOf(0.154),12));
        System.out.println("18期:" + aprToIRR(BigDecimal.valueOf(0.154),18));
        System.out.println("24期:" + aprToIRR(BigDecimal.valueOf(0.154),24));


        System.out.println("1期:" + aprToIRRNew(BigDecimal.valueOf(0.154),1));
        System.out.println("3期:" + aprToIRRNew(BigDecimal.valueOf(0.154),3));
        System.out.println("6期:" + aprToIRRNew(BigDecimal.valueOf(0.154),6));
        System.out.println("9期:" + aprToIRRNew(BigDecimal.valueOf(0.154),9));
        System.out.println("12期:" + aprToIRRNew(BigDecimal.valueOf(0.154),12));
        System.out.println("18期:" + aprToIRRNew(BigDecimal.valueOf(0.154),18));
        System.out.println("24期:" + aprToIRRNew(BigDecimal.valueOf(0.154),24));
    }

    @Test
    public void irrToAPRTest(){
        System.out.println("3期转换APR"+FunctionTools.irrToAPR(BigDecimal.valueOf(0.2295), 3).setScale(4,BigDecimal.ROUND_HALF_UP));
        System.out.println("6期转换APR"+FunctionTools.irrToAPR(BigDecimal.valueOf(0.2594), 6).setScale(4,BigDecimal.ROUND_HALF_UP));
        System.out.println("9期转换APR"+FunctionTools.irrToAPR(BigDecimal.valueOf(0.2692), 9).setScale(4,BigDecimal.ROUND_HALF_UP));
        System.out.println("12期转换APR"+FunctionTools.irrToAPR(BigDecimal.valueOf(0.2731), 12).setScale(4,BigDecimal.ROUND_HALF_UP));
        System.out.println("18期转换APR"+FunctionTools.irrToAPR(BigDecimal.valueOf(0.2743), 18).setScale(4,BigDecimal.ROUND_HALF_UP));
        System.out.println("24期转换APR"+FunctionTools.irrToAPR(BigDecimal.valueOf(0.2724), 24).setScale(4,BigDecimal.ROUND_HALF_UP));
    }

}