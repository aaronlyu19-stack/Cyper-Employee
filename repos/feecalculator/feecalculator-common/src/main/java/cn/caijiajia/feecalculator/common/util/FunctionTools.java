package cn.caijiajia.feecalculator.common.util;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import org.joda.time.DateTime;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author yinjiaqi, lujie
 * @Date 2018/7/16 下午4:28
 */
public class FunctionTools {


    //一年中的月份数字常量
    private static final Integer MONTHS_OF_YEARS = 12;

    //一年中的天数数字常量
    private static final Integer MONTHS_OF_DAYS = 360;

    //一月中的天数数字常量
    private static final Integer DAYS_OF_MONTHS = 30;

    //365改360 --放还款天数统一（20210727）
    public static final Integer YEAR_OF_DAY = 360;

    //默认小数点位数
    public static final int DEFAULT_BIGDECIMAL_SCALE = 15;
    //Int 类型小数点位数
    private static final int INT_TYPE_BIGDECIMAL_SCALE = 0;
    //丢弃位处理方式，参考DecimalFormat API
    public static final RoundingMode DEFAULT_BIGDECIMAL_ROUNDINGMODE = RoundingMode.HALF_UP;

    private static final BigDecimal RATE_UPPER_LIMIT = BigDecimal.valueOf(0.36);

    public static final BigDecimal ONE_HUNDRED = new BigDecimal(100);


    /**
     * excel中PMT函数,计算贷款分期每期固定付款额或固定利率（pv等于-1时，返回的即是固定利率）
     * 官方说明：https://support.office.com/zh-cn/article/PMT-%E5%87%BD%E6%95%B0-0214DA64-9A63-4996-BC20-214433FA6441
     *
     * @param rate 各期利率（月利率）
     * @param nper 总期数
     * @param pv   贷款金额
     * @return
     */
    public static BigDecimal PMT(BigDecimal rate, BigDecimal nper, BigDecimal pv) {
        // 利率为0时，直接等额拆分贷款总额
        if (rate.compareTo(BigDecimal.ZERO) == 0) {
            return pv.divide(nper, DEFAULT_BIGDECIMAL_SCALE, BigDecimal.ROUND_HALF_UP).abs();
        }

        BigDecimal v = rate.add(BigDecimal.valueOf(1));

        BigDecimal t = nper.negate();

        BigDecimal temp = pv.multiply(rate).negate();

        BigDecimal t2 = BigDecimal.valueOf(1).subtract(BigDecimal.valueOf(Math.pow(v.doubleValue(), t.doubleValue())));
        return temp.divide(t2, DEFAULT_BIGDECIMAL_SCALE, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * 日利息计算
     * @param principal 借款本金
     * @param annualFeeRate 年化费率
     * @param days N日
     * @return principal * annualFeeRate / days_of_year * days
     */
    public static int calcDaysAmount(Integer principal, BigDecimal annualFeeRate, Integer days) {
        return FunctionTools.formatBigDecimal2Tnt(new BigDecimal(principal)
                .multiply(BigDecimal.valueOf(days))
                .multiply(annualFeeRate)
                .divide(new BigDecimal(FunctionTools.MONTHS_OF_DAYS), DEFAULT_BIGDECIMAL_SCALE, BigDecimal.ROUND_HALF_UP)
        );
    }

    public static BigDecimal calcDayRate(BigDecimal annualFeeRate){
        return new BigDecimalBuilder(annualFeeRate).divide(MONTHS_OF_DAYS).valueof();
    }

    /**
     * excel中PV函数，与PMT函数相反，用于根据固定利率计算可贷款或投资的现值
     * 官方说明：https://support.office.com/zh-cn/article/pv-%E5%87%BD%E6%95%B0-23879d31-0e02-4321-be01-da16e8168cbd
     *
     * @param rate 各期利率
     * @param nper 总期数
     * @param pmt  每期的付款金额或利率
     * @return 可贷款或投资总额
     */
    public static BigDecimal PV(BigDecimal rate, BigDecimal nper, BigDecimal pmt) {

        BigDecimal v = rate.add(BigDecimal.valueOf(1));

        BigDecimal t = nper.negate();

        BigDecimal t2 = BigDecimal.valueOf(1).subtract(BigDecimal.valueOf(Math.pow(v.doubleValue(), t.doubleValue())));

        return pmt.negate().divide(rate, DEFAULT_BIGDECIMAL_SCALE, BigDecimal.ROUND_HALF_UP).multiply(t2);
    }

    /**
     * 根据年化费率计算对应等本等息月手续费费率
     * 先用年化费率根据PMT函数计算出总应还金额，然后在计算等本等息请款下每期应还手续费，最后算出手续费率
     *
     * @return 等本等息月手续费费率
     */
    public static BigDecimal calcMonthFeeRate(BigDecimal annualFeeRate, Integer stageNo, Integer principal) {
        if (annualFeeRate == null) {
            return null;
        }
        if (BigDecimal.ZERO.compareTo(annualFeeRate) >= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal monthAmount = calPMT(annualFeeRate, principal, stageNo);
        return monthAmount.multiply(BigDecimal.valueOf(stageNo)).subtract(BigDecimal.valueOf(principal))
                .divide(BigDecimal.valueOf(stageNo), DEFAULT_BIGDECIMAL_SCALE, DEFAULT_BIGDECIMAL_ROUNDINGMODE)
                .divide(BigDecimal.valueOf(principal), DEFAULT_BIGDECIMAL_SCALE, DEFAULT_BIGDECIMAL_ROUNDINGMODE);
    }

    public static BigDecimal irrToAPR(BigDecimal annualFeeRate, Integer stageNo){
        return calcMonthFeeRate(annualFeeRate, stageNo, BigDecimal.ONE.intValue()).multiply(BigDecimal.valueOf(MONTHS_OF_YEARS));
    }

    /**
     * 等额本息法 总还款金额=[总本金×PMT年化利率1/12×(1+PMT年化利率1/12)^总期数]÷[(1+PMT年化利率1/12)^总期数-1]
     *
     * @param pmtAnnualRate 年化利率 如年化利率3.0%则传入0.03
     * @param principal     本金
     * @param nper          总期数
     * @return 总费用
     */
    public static BigDecimal calPMT(BigDecimal pmtAnnualRate, int principal, int nper) {
        return PMT(toMonthFeeRate(pmtAnnualRate), new BigDecimal(nper), new BigDecimal(principal).negate());
    }

    /**
     * 等额本息法
     */
    @Deprecated
    public static Integer calEPF(BigDecimal pmt1AnnualRate, BigDecimal pmt2AnnualRate, int principal, int nper) {
        //年利率转换为月利率
        BigDecimal pmt1Fee = calPMT(pmt1AnnualRate, principal, nper);
        BigDecimal pmt2Fee = calPMT(pmt2AnnualRate, principal, nper);
        BigDecimal fee = pmt1Fee.subtract(pmt2Fee);

        return formatBigDecimal2Tnt(fee);
    }

    /**
     * 费率本金法  总还款金额=总本金*年费率/12
     */
    @Deprecated
    public static Integer calRP(BigDecimal
                                        annualFeeRate, int principal) {
        BigDecimal fee =
                new BigDecimal(principal).multiply(annualFeeRate).divide(new BigDecimal(MONTHS_OF_YEARS), DEFAULT_BIGDECIMAL_SCALE, DEFAULT_BIGDECIMAL_ROUNDINGMODE);
        return formatBigDecimal2Tnt(fee);
    }

    /**
     * 费率本息法 （总本金+总利息）*年费率/12
     */
    @Deprecated
    public static Integer calRPF(BigDecimal
                                         annualFeeRate, int principal, int fee) {
        Preconditions.checkNotNull(annualFeeRate, "annualFeeRate is not null!");
        int pfVal = principal + fee;
        BigDecimal additionalFee = new BigDecimal(pfVal).multiply(annualFeeRate).divide(new BigDecimal(MONTHS_OF_YEARS), DEFAULT_BIGDECIMAL_SCALE, DEFAULT_BIGDECIMAL_ROUNDINGMODE);
        return formatBigDecimal2Tnt(additionalFee);
    }

    /**
     * 利率占比法 资方利息*(对客利率-资金利率)/对客利率
     */
    @Deprecated
    public static Integer calIRR(BigDecimal
                                         feeRate1, BigDecimal feeRate2, Integer fee) {
        Preconditions.checkNotNull(feeRate1, "annualFeeRate is not null!");
        Preconditions.checkNotNull(feeRate2, "annualFeeRate is not null!");
        BigDecimal retFee = new BigDecimalBuilder(feeRate2).subtract(feeRate1).multiply(fee).divide(feeRate2).valueof();

        return formatBigDecimal2Tnt(retFee);
    }

    /**
     * 分成比例法
     */
    @Deprecated
    public static Integer calDR(BigDecimal
                                        divideRate, Integer bankFee) {
        BigDecimal additionalFee = new BigDecimal(bankFee).multiply(divideRate);
        return formatBigDecimal2Tnt(additionalFee);
    }


    /**
     * 零附加费法
     */
    @Deprecated
    public static Integer calZero() {
        return 0;
    }

    /**
     * @param val
     * @return
     */
    public static int formatBigDecimal2Tnt(BigDecimal val) {
        return val.setScale(INT_TYPE_BIGDECIMAL_SCALE, BigDecimal.ROUND_HALF_UP).intValue();
    }

    /**
     * 年利息转月利率
     *
     * @param yearFeeRate 年利率
     * @return 月利率
     */
    public static BigDecimal toMonthFeeRate(BigDecimal yearFeeRate) {
        return yearFeeRate.divide(BigDecimal.valueOf(MONTHS_OF_YEARS), DEFAULT_BIGDECIMAL_SCALE, DEFAULT_BIGDECIMAL_ROUNDINGMODE);
    }

    public static boolean overUpperLimit(BigDecimal realAnnualFeeRate) {
        if (realAnnualFeeRate == null) {
            return false;
        }
        return realAnnualFeeRate.compareTo(RATE_UPPER_LIMIT) > 0;
    }

    /**
     * 名义IRR
     * @param principal 总本金
     * @param totalAmount 总还款金额
     * @param stage 总期数
     * @return  名义IRR
     */
    public static BigDecimal calcNominalIRR(Integer principal, Integer totalAmount, Integer stage){
        int fee = totalAmount - principal;
        return new BigDecimal(fee).divide(new BigDecimal(principal), DEFAULT_BIGDECIMAL_SCALE, DEFAULT_BIGDECIMAL_ROUNDINGMODE)
                .divide(new BigDecimal(stage), DEFAULT_BIGDECIMAL_SCALE, DEFAULT_BIGDECIMAL_ROUNDINGMODE)
                .multiply(new BigDecimal(MONTHS_OF_YEARS));
    }

    /**
     * APR转换成IRR
     *
     * @param apr APR
     * @param stage 期数
     * @return IRR 对应IRR
     */
    public static BigDecimal aprToIRR(BigDecimal apr, int stage) {
        // 模拟借款本金，尽可能大已提高精度，不可用Integer.MAX_VALUE
        final Integer pv = 210000000;
        List<Integer> amountList = Lists.newArrayList();
        for (int i = 1; i <= stage; i++) {
            BigDecimal preInterest = new BigDecimalBuilder(pv).multiply(apr).divide(MONTHS_OF_YEARS).valueof();
            BigDecimal prePrincipal = new BigDecimalBuilder(pv)
                    .divide(stage).valueof();
            amountList.add(preInterest.add(prePrincipal).intValue());
        }
        return calcIRR(pv, amountList);
    }


    /**
     * 按日反算IRR
     *
     * @param principal 借款本金
     * @param firstInterestDate 起息日
     * @param planInfoMap   每期还款日及总金额
     * @return
     */
    public static BigDecimal calcIRRByDay(Integer principal,Date firstInterestDate, Map<Date,Integer> planInfoMap) {

        DateTime startDate = DateUtil.getStartDateTimeOfDay(firstInterestDate).minusDays(1);

        Date loop = startDate.toDate();
        // 最后一个还款日
        Date lastRepayDate = planInfoMap.keySet().stream().max(Date::compareTo).orElse(null);

        List<Integer> stagePlanAmounts = Lists.newArrayList();
        while (loop.compareTo(lastRepayDate) < 0) {
            loop = new DateTime(loop).plusDays(1).toDate();
            stagePlanAmounts.add(planInfoMap.getOrDefault(loop, 0));
        }
        // 日利息反算为IRR函数结果*360，因方法内部已经*12，所以这里再*30
        return calcIRR(principal, stagePlanAmounts).multiply(BigDecimal.valueOf(DAYS_OF_MONTHS));
    }

    /**
     * Excel IRR 算法Java实现
     * IRR=a+[NPVa/(NPVa-NPVb)]*(b-a)
     * https://zhidao.baidu.com/question/210045181.html
     *
     * @param principal 借款本金
     * @param stagePlanAmounts 每期应还总金额
     * @return IRR
     */

    public static BigDecimal calcIRR(Integer principal, List<Integer> stagePlanAmounts) {

        /*最大迭代次数*/
        int LOOPNUM = 1000;
        /*最小差异*/
        double MINDIF = 0.00000000001;

        List<Integer> inputList = getValues(principal, stagePlanAmounts);
        double flowOut = inputList.get(0);
        double minValue = 0d;
        double maxValue = 1d;
        double resultValue = 0d;
        while (LOOPNUM > 0) {
            resultValue = (minValue + maxValue) / 2;
            double npv = NPV(inputList, resultValue);
            if (Math.abs(flowOut + npv) < MINDIF) {
                break;
            } else if (Math.abs(flowOut) > npv) {
                maxValue = resultValue;
            } else {
                minValue = resultValue;
            }
            LOOPNUM--;
        }
        return BigDecimal.valueOf(resultValue).multiply(new BigDecimal(MONTHS_OF_YEARS)).setScale(DEFAULT_BIGDECIMAL_SCALE, DEFAULT_BIGDECIMAL_ROUNDINGMODE);
    }

    /**
     * 折现率
     * http://www.caohaifeng.com/view/311.html
     */
    private static double NPV(List<Integer> inputFlowList, double rate) {
        double npv = 0d;
        for (int i = 1; i < inputFlowList.size(); i++) {
            npv += inputFlowList.get(i) / Math.pow(1 + rate, i);
        }
        return npv;
    }

    private static List<Integer> getValues(Integer principal, List<Integer> stagePlanAmounts) {
        stagePlanAmounts.add(0, -principal);
        return stagePlanAmounts;
    }

    /**
     *除 100
     * @param bigDecimal val
     * @return  val / 100
     */
    public static BigDecimal divide100(BigDecimal bigDecimal) {
        return bigDecimal != null ? bigDecimal.divide(ONE_HUNDRED) : null;
    }

    /**
     * 乘 100
     * @param bigDecimal val
     * @return val * 100
     */
    public static BigDecimal multiply100(BigDecimal bigDecimal) {
        return bigDecimal != null ? bigDecimal.multiply(ONE_HUNDRED) : null;
    }


    /**
     * 利息=提前结清当期的本金*对客利率（靠档后的利率）／360*实际占用天数
     */
    public static Integer calcFee(Integer principal, BigDecimal feeRate,
                                  Integer capitalUesDays) {
        Preconditions.checkNotNull(principal, "principal is null!");
        Preconditions.checkNotNull(feeRate, "feeRate is null!");
        Preconditions.checkNotNull(capitalUesDays, "capitalUesDays is null!");
        return new BigDecimalBuilder(feeRate).multiply(principal).multiply(capitalUesDays).divide(MONTHS_OF_DAYS).intValue();

    }

    public static BigDecimal yuanToFen(Integer fen) {
        if (fen == null) {
            return null;
        }
        return ONE_HUNDRED.multiply(BigDecimal.valueOf(fen));
    }

    /**
     * 利息=剩余本金*利率/365*本金占用天数
     * 365改360 --放还款天数统一（20210727）
     * @param principal
     * @param feeRate
     * @param capitalUesDays
     * @return
     */
    public static Integer calcFeeByDay(Integer principal, BigDecimal feeRate, Integer capitalUesDays){
        return new BigDecimalBuilder(feeRate).multiply(principal).multiply(capitalUesDays).divide(YEAR_OF_DAY).intValue();
    }

}
