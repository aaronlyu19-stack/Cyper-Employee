package cn.caijiajia.channelcore.utils;

import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Objects;

/**
 * @author xun.wang 2020/9/22
 * @version 1.0.0
 * @remark
 */
public abstract  class NumberUtil {
  public static final String NUM_PARTTER="#.00";
  //默认0
  private static final String DEFAULT_ZERO = "0.00";

  public static String formatNumber(BigDecimal amt){
    return formatNumber(amt,NUM_PARTTER);
  }
  public static String formatNumber(BigDecimal amt,String partter){
    DecimalFormat df=new DecimalFormat(partter);
    return df.format(amt);
  }
  public static BigDecimal add(Number a, Number b){
    return new BigDecimal(a.toString()).add(new BigDecimal(b.toString())).setScale(2,BigDecimal.ROUND_DOWN);
  }
  public static BigDecimal subtract(Number a, Number b){
    return new BigDecimal(a.toString()).subtract(new BigDecimal(b.toString())).setScale(2,BigDecimal.ROUND_DOWN);
  }

  /**
   * 乘法
   * @param a
   * @param b
   * @return
   */
  public static BigDecimal multiply(Number a, Number b){
    return new BigDecimal(a.toString()).multiply(new BigDecimal(b .toString())).setScale(2,BigDecimal.ROUND_DOWN);
  }

  /**
   * 除
   * @param a
   * @param b
   * @return
   */
  public static BigDecimal divide(Number a, Number b){
    return 	divide(a,b,2);
  }
  public static String toPlainString(BigDecimal num){
    return NumberUtil.divide(num,100).toPlainString();
  }
  public static BigDecimal divide(Number a, Number b,int digit){
    if(a.doubleValue()==0){
      return new BigDecimal("0.00");
    }
    return 	new BigDecimal(a.toString()).
            divide(new BigDecimal(b.toString()),digit, BigDecimal.ROUND_DOWN);
  }

  public static BigDecimal divide(String a, String b,int digit){
    return 	new BigDecimal(a).
            divide(new BigDecimal(b),digit, BigDecimal.ROUND_DOWN);
  }

  public static  BigDecimal divideOneHundred(Number a){
    return divide(a,100);
  }

  public static int max(List<Integer> nums){
    return nums.stream().max((a,b)->{
      if(a>b){
        return 1;
      }else if(a<b){
        return -1;
      }else{
        return 0;
      }
    }).get();
  }


  public static int transNum(BigDecimal a,BigDecimal b,BigDecimal c){
    return (a.divide(b,5,5).multiply(c)).intValue();
  }

  public static BigDecimal val(Integer i) {
      return i != null ? BigDecimal.valueOf(i) : BigDecimal.ZERO;
  }


  public static void main(String[] args) {
    System.out.println(divide(100000,100,2));
    System.out.println(divide("100000","100",2));
  }

  public static String fen2Yuan(Integer value){
    if (value != null) {
      DecimalFormat df = new DecimalFormat("0.00");
      return df.format((float) value / 100);
    }
    return "0.00";
  }

  public static BigDecimal fen2Yuan(Integer value, Integer scale){
    if (Objects.isNull(value)) {
      return new BigDecimal(0).setScale(scale);
    }
    return new BigDecimal(NumberUtil.fen2Yuan(value)).setScale(scale, RoundingMode.HALF_UP);
  }
  public static BigDecimal fen2Yuan(String value, Integer scale){
    if (StringUtils.isBlank(value)) {
      return new BigDecimal(0).setScale(scale);
    }
    return new BigDecimal(NumberUtil.fen2Yuan(Integer.valueOf(value))).setScale(scale, RoundingMode.HALF_UP);
  }

  public static Double fen2YuanDouble(Integer value){
    if (value != null) {
      return new BigDecimal(value).divide(new BigDecimal(100),2, BigDecimal.ROUND_DOWN).doubleValue();
    }
    return Double.parseDouble("0");
  }

  public static Integer yuan2Fen(String value){
    if (value != null) {
      double v = Double.parseDouble(value) * 100;
      return (int) v;
    }
    return 0;
  }

  public static Integer yuan2Fen(Double value){
    if (value != null) {
      double v = value * 100;
      return (int) v;
    }
    return 0;
  }


  public static Integer transToInteger(String number){
    return StringUtils.isBlank(number)?0:Integer.parseInt(number);
  }

  public static Integer multiply(Integer value1,Double value2,Integer cale){
    BigDecimal d = BigDecimal.valueOf(value1);
    BigDecimal r = BigDecimal.valueOf(value2);
    BigDecimal i = d.multiply(r).setScale(cale, RoundingMode.HALF_UP);
    return i.intValue();
  }

  /**
   * 将年利率转换为日利率
   * 该方法主要用于金融计算中，将年化的利率转换为每日的利率值
   * 在银行和金融领域，这种转换是必要的，因为很多金融产品的利息是按日计算的
   * 通过此方法可以更精确地计算出每日的利息金额
   *
   * @param yearRate 年利率，表示每年的利率值，可以是整数或小数
   * @return 返回日利率，是一个BigDecimal类型的值，保留了足够的精度
   */
  public static BigDecimal yearRate2dayRate(Number yearRate,Integer scale){
      if(Objects.isNull(yearRate)){
          return new BigDecimal(DEFAULT_ZERO);
      }
      return divide(yearRate,360,Objects.nonNull(scale)?scale:2);
  }

  /**
   * 元转分,默认0
   * @param value 元
   * @return 分
   */
  public static Integer yuan2Fen(BigDecimal value){
    if (value != null) {
      return value.multiply(new BigDecimal(100)).setScale(2, RoundingMode.DOWN).intValue();
    }
    return 0;
  }

  /**
   * 获取integer的值,默认0
   * @param amount amount
   * @return intValue
   */
  public static int intValue(Integer amount){
    if(Objects.isNull(amount)) return 0;
    return amount;
  }

}
