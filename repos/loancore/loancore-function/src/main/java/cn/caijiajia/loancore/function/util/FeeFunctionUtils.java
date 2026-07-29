package cn.caijiajia.loancore.function.util;

import cn.caijiajia.loancore.common.type.CycleType;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import com.google.common.collect.Lists;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class FeeFunctionUtils {
  //一年中的月份数字常量
  private static final Integer MONTHS_OF_YEARS = 12;
  //一年中的天数数字常量
  private static final Integer DAYS_OF_YEARS = 360;
  //一月中的天数数字常量
  public static final Integer DAYS_OF_MONTHS = 30;
  // 费率上限 36%
  private static final BigDecimal RATE_UPPER_LIMIT = new BigDecimal("0.36");

  private static final BigDecimal ONE_HUNDRED = new BigDecimal(100);

  /**
   * excel中PMT函数,计算贷款分期每期固定付款额或固定利率
   * 官方说明：https://support.office.com/zh-cn/article/PMT-%E5%87%BD%E6%95%B0-0214DA64-9A63-4996-BC20-214433FA6441
   *
   * @param rate 贷款利率（期利率）
   * @param nper 总投资期
   * @param pv   投资现值（负数）
   * @return 每期的付款金额
   */
  public static BigDecimal PMT(BigDecimal rate, int nper, BigDecimal pv) {
    // 利率为0时，直接等额拆分贷款总额
    if (rate.compareTo(BigDecimal.ZERO) == 0) {
      return pv.divide(BigDecimal.valueOf(nper), BigDecimalUtil.DEFAULT_SCALE, BigDecimalUtil.DEFAULT_ROUNDINGMODE).abs();
    }

    BigDecimal v = rate.add(BigDecimal.valueOf(1));

    BigDecimal temp = pv.multiply(rate).negate();

    BigDecimal t2 = BigDecimal.valueOf(1).subtract(BigDecimalUtil.pow(v, -nper));
    return temp.divide(t2, BigDecimalUtil.DEFAULT_SCALE, BigDecimalUtil.DEFAULT_ROUNDINGMODE);
  }

  /**
   * 等额本息每期总还款额计算
   * 总还款金额=[总本金×PMT年化利率1/12×(1+PMT年化利率1/12)^总期数]÷[(1+PMT年化利率1/12)^总期数-1]
   *
   * @param pmtAnnualRate 年化利率 如年化利率3.0%则传入0.03
   * @param principal     本金
   * @param loanTerm      总期数
   * @return 每期总应还
   */
  public static BigDecimal PMT(BigDecimal pmtAnnualRate, BigDecimal principal, int loanTerm) {
    return PMT(toMonthFeeRate(pmtAnnualRate), loanTerm, principal.negate());
  }

  /**
   * excel中PV函数，与PMT函数相反，用于根据固定利率计算可贷款或投资的现值
   * 官方说明：https://support.office.com/zh-cn/article/pv-%E5%87%BD%E6%95%B0-23879d31-0e02-4321-be01-da16e8168cbd
   *
   * @param rate 期利率
   * @param nper 总期数
   * @param pmt  每期的付款金额
   * @return 可贷款或投资总额
   */
  public static BigDecimal PV(BigDecimal rate, int nper, BigDecimal pmt) {
    BigDecimal v = rate.add(BigDecimal.valueOf(1));

    BigDecimal t2 = BigDecimal.valueOf(1).subtract(v.pow(-nper));

    return pmt.negate().divide(rate, BigDecimalUtil.DEFAULT_SCALE, BigDecimalUtil.DEFAULT_ROUNDINGMODE).multiply(t2);
  }

  /**
   * 年利率转日利率
   *
   * @param annualFeeRate 年利率
   * @return 日利率
   */
  public static BigDecimal toDayFeeRate(BigDecimal annualFeeRate) {
    return new BigDecimalBuilder(annualFeeRate).divide(BigDecimalUtil.build(DAYS_OF_YEARS)).decimalScale();
  }


  /**
   * 计算期利率
   *
   * @param annualRate         年化利率
   * @param cycleType          周期类型
   * @param cycleIntervalValue 周期间隔
   * @return 期利率
   */
  public static BigDecimal toTermRate(BigDecimal annualRate, CycleType cycleType, int cycleIntervalValue) {
    BigDecimal termRate;
    switch (cycleType) {
      case Y:
        termRate = annualRate;
        break;
      case M:
        termRate = FeeFunctionUtils.toMonthFeeRate(annualRate);
        break;
      case D:
        termRate = FeeFunctionUtils.toDayFeeRate(annualRate);
        break;
      default:
        throw new LoanBizException(ErrorResponseEnum.PARAM_CHECK_FAIL_NULL);
    }
    return termRate.multiply(new BigDecimal(cycleIntervalValue));
  }


  /**
   * 年利率转月利率
   *
   * @param yearFeeRate 年利率
   * @return 月利率
   */
  public static BigDecimal toMonthFeeRate(BigDecimal yearFeeRate) {
    return yearFeeRate.divide(BigDecimal.valueOf(MONTHS_OF_YEARS), BigDecimalUtil.DEFAULT_SCALE, BigDecimalUtil.DEFAULT_ROUNDINGMODE);
  }

  /**
   * 根据年化费率计算对应等本等息月手续费费率
   * 先用年化费率根据PMT函数计算出总应还金额，然后在计算等本等息请款下每期应还手续费，最后算出手续费率
   * 【非月利率】
   *
   * @return 【等本等费】月手续费费率
   */
  private static BigDecimal calcMonthFeeRate(BigDecimal annualFeeRate, int stageNo) {
    if (annualFeeRate == null) {
      return null;
    }
    if (BigDecimal.ZERO.compareTo(annualFeeRate) >= 0) {
      return BigDecimal.ZERO;
    }
    BigDecimal monthAmount = PMT(annualFeeRate, BigDecimal.ONE, stageNo);
    return monthAmount.multiply(BigDecimal.valueOf(stageNo)).subtract(BigDecimal.ONE)
        .divide(BigDecimal.valueOf(stageNo), BigDecimalUtil.DEFAULT_SCALE, BigDecimalUtil.DEFAULT_ROUNDINGMODE);
  }


  /**
   * 利率是否超挡板（36%）
   *
   * @param realAnnualFeeRate
   * @return
   */
  public static boolean overUpperLimit(BigDecimal realAnnualFeeRate) {
    if (realAnnualFeeRate == null) {
      return false;
    }
    return realAnnualFeeRate.compareTo(RATE_UPPER_LIMIT) > 0;
  }

  /**
   * 名义IRR
   *
   * @param principal   总本金
   * @param totalAmount 总还款金额
   * @param stage       总期数
   * @return 名义IRR
   */
  public static BigDecimal calcNominalIRR(BigDecimal principal, BigDecimal totalAmount, int stage) {
    BigDecimal totalFee = totalAmount.subtract(principal);
    return totalFee.divide(principal, BigDecimalUtil.DEFAULT_SCALE, BigDecimalUtil.DEFAULT_ROUNDINGMODE)
        .divide(new BigDecimal(stage), BigDecimalUtil.DEFAULT_SCALE, BigDecimalUtil.DEFAULT_ROUNDINGMODE)
        .multiply(new BigDecimal(MONTHS_OF_YEARS));
  }

  /**
   * APR转换成IRR
   *
   * @param apr   APR
   * @param stage 期数
   * @return IRR 对应IRR
   */
  public static BigDecimal aprToIRR(BigDecimal apr, int stage) {
    // 模拟借款本金，尽可能大已提高精度，不可用Integer.MAX_VALUE
    final BigDecimal pv = new BigDecimal("210000000");
    List<BigDecimal> amountList = Lists.newArrayList();
    for (int i = 1; i <= stage; i++) {
      BigDecimal preInterest = new BigDecimalBuilder(BigDecimalUtil.build(pv)).multiply(apr).divide(BigDecimalUtil.build(MONTHS_OF_YEARS)).decimalScale();
      BigDecimal prePrincipal = new BigDecimalBuilder(BigDecimalUtil.build(pv))
          .divide(BigDecimalUtil.build(stage)).decimalScale();
      amountList.add(preInterest.add(prePrincipal));
    }
    return calcIRR(pv, amountList);
  }

  /**
   * 实际利率转化名义利率（IRR转APR）
   *
   * @param annualFeeRate 年利率
   * @param stageNo       期数
   * @return APR
   */
  public static BigDecimal irrToAPR(BigDecimal annualFeeRate, int stageNo) {
    return calcMonthFeeRate(annualFeeRate, stageNo).multiply(BigDecimal.valueOf(MONTHS_OF_YEARS));
  }

  /**
   * 按日反算IRR
   *
   * @param principal         借款本金
   * @param firstInterestDate 起息日
   * @param planInfoMap       每期还款日及总金额
   * @return IRR
   */
  public static BigDecimal calcIRRByDay(int principal, LocalDate firstInterestDate, Map<LocalDate, BigDecimal> planInfoMap) {

    LocalDate loop = firstInterestDate.minusDays(1);

    // 最后一个还款日
    LocalDate lastRepayDate = planInfoMap.keySet().stream().max(LocalDate::compareTo).orElse(null);

    List<BigDecimal> stagePlanAmounts = Lists.newArrayList();
    while (loop.isBefore(lastRepayDate)) {
      loop = loop.plusDays(1);
      stagePlanAmounts.add(planInfoMap.getOrDefault(loop, BigDecimal.ZERO));
    }
    // 日利息反算为IRR函数结果*360，因方法内部已经*12，所以这里再*30
    return calcIRR(new BigDecimal(principal), stagePlanAmounts).multiply(BigDecimal.valueOf(DAYS_OF_MONTHS));
  }

  public static BigDecimal calcIRR(Integer principal, List<Integer> stageAmounts) {
    return calcIRR(BigDecimal.valueOf(principal), stageAmounts.stream().map(BigDecimal::valueOf).collect(Collectors.toList()));
  }

  /**
   * Excel IRR 算法Java实现
   * IRR=a+[NPVa/(NPVa-NPVb)]*(b-a)
   * https://zhidao.baidu.com/question/210045181.html
   *
   * @param principal    借款本金
   * @param stageAmounts 每期应还总金额
   * @return IRR 因IRR无法直接计算，只能以二分法不断循环近似求解，为减少系统压力，返回结果只精确到小数点后11位
   */
  public static BigDecimal calcIRR(BigDecimal principal, List<BigDecimal> stageAmounts) {
    if (BigDecimalUtil.equals(principal,BigDecimal.ZERO)) {
      return BigDecimal.ZERO;
    }
    /*最大迭代次数*/
    int loopNum = 1000;
    /*最小差异*/
    BigDecimal minDiff = new BigDecimal("0.00000000001");

    BigDecimal flowOut = principal.negate();
    BigDecimal minValue = BigDecimal.ZERO;
    BigDecimal maxValue = BigDecimal.ONE;
    BigDecimal resultValue = BigDecimal.ZERO;
    while (loopNum > 0) {
      resultValue = BigDecimalUtil.avg(minValue, maxValue);
      BigDecimal npv = NPV(stageAmounts, resultValue);
      if (flowOut.add(npv).abs().compareTo(minDiff) < 0) {
        break;
      }
      if (flowOut.abs().compareTo(npv) > 0) {
        maxValue = resultValue;
      } else {
        minValue = resultValue;
      }
      loopNum--;
    }
    return resultValue.multiply(new BigDecimal(MONTHS_OF_YEARS)).setScale(11, BigDecimalUtil.DEFAULT_ROUNDINGMODE);
  }

  /**
   * 折现率
   * https://support.microsoft.com/zh-cn/office/npv-%E5%87%BD%E6%95%B0-8672cb67-2576-4d07-b67b-ac28acf2a568
   *
   * @param stageAmounts 每期金额（有序）
   * @param rate         贴现率
   * @return 期望值
   */
  private static BigDecimal NPV(List<BigDecimal> stageAmounts, BigDecimal rate) {
    BigDecimal npv = BigDecimal.ZERO;
    for (int i = 0; i < stageAmounts.size(); i++) {
      int stageNo = i + 1;

      BigDecimal th = BigDecimalUtil.divide(stageAmounts.get(i), rate.add(BigDecimal.ONE).pow(stageNo));
      npv = npv.add(th);
    }
    return npv;
  }

  /**
   * 除100
   *
   * @param bigDecimal val
   * @return val/100
   */
  public static BigDecimal divide100(BigDecimal bigDecimal) {
    return bigDecimal != null ? bigDecimal.divide(ONE_HUNDRED, BigDecimalUtil.DEFAULT_SCALE, BigDecimalUtil.DEFAULT_ROUNDINGMODE) : null;
  }

  /**
   * 元转分
   *
   * @param yuan 元
   * @return 元*100
   */
  public static BigDecimal yuanToFen(BigDecimal yuan) {
    if (yuan == null) {
      return null;
    }
    return ONE_HUNDRED.multiply(yuan);
  }

  public static BigDecimal calcFeeByDayRate(BigDecimal principal,
                                            BigDecimal dayRate,
                                            int days) {
    return principal
        .multiply(BigDecimal.valueOf(days))
        .multiply(dayRate)
        .setScale(BigDecimalUtil.DEFAULT_SCALE, BigDecimalUtil.DEFAULT_ROUNDINGMODE);
  }

  public static BigDecimal calcFeeByTermRate(BigDecimal leftPrincipal,
                                             BigDecimal termRate) {
    return leftPrincipal.multiply(termRate).setScale(BigDecimalUtil.DEFAULT_SCALE, BigDecimalUtil.DEFAULT_ROUNDINGMODE);
  }

}
