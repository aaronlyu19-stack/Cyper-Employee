package cn.caijiajia.channelcore.difference.zhx.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Objects;

public class BigDecimalUtil {

	private static final BigDecimal BigDecimal_ZERO = new BigDecimal("0.00");

    /**
     * 判断是否为空或0
     *
     * @param arg
     * @return
     */
    public static boolean isEmpty(BigDecimal arg) {
        if (Objects.isNull(arg) || BigDecimal.ZERO.equals(arg) || BigDecimal_ZERO.equals(arg)) {
            return true;
        }
        return false;
    }
    
    /**
     * <strong>BigDecimal 格式化字符串</strong>
     * @param val
     * @param fomatVal "#.00"
     * @param roundingMode
     * @return
     */
    public static String formtStr(BigDecimal val , String fomatVal , 
    		    RoundingMode roundingMode) {
    	if (val == null) {
    		return null;
    	}
    	DecimalFormat df = new DecimalFormat(fomatVal);
    	df.setRoundingMode(roundingMode);
    	return df.format(val);
    }
    
    public static void main(String[] args) {
    	System.out.println(BigDecimalUtil.formtStr(new BigDecimal("35.999"), "#.00", RoundingMode.UP));
	}
    

    /**
     * 乘法（精确小数点后2位、四舍五入）
     *
     * @param arg1
     * @param arg2
     * @return
     */
    public static BigDecimal multiply(BigDecimal arg1, BigDecimal arg2) {
        if (isEmpty(arg1) || isEmpty(arg2)) {
            return BigDecimal.ZERO;
        }
        return arg1.multiply(arg2).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 除法（精确小数点后2位、四舍五入）
     *
     * @param arg1
     * @param arg2
     * @return
     */
    public static BigDecimal divide(BigDecimal arg1, BigDecimal arg2) {
        if (isEmpty(arg1) || isEmpty(arg2)) {
            return BigDecimal.ZERO;
        }
        return BigDecimalUtil.divide(arg1, arg2, 2);
    }

    /**
     * 除法（四舍五入）
     *
     * @param arg1
     * @param arg2
     * @param scale 精确几位数
     * @return
     */
    public static BigDecimal divide(BigDecimal arg1, BigDecimal arg2, int scale) {
        if (isEmpty(arg1) || isEmpty(arg2)) {
            return BigDecimal.ZERO;
        }
        return arg1.divide(arg2, scale, RoundingMode.HALF_UP);
    }

    /**
     * 返回值，精确小数点后2位、四舍五入
     *
     * @param arg
     * @return
     */
    public static BigDecimal valueOf(BigDecimal arg) {
        if (isEmpty(arg)) {
            return BigDecimal.ZERO;
        }
        return arg.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 比较两个值的大小
     * arg1 > arg2 返回1
     * arg1 < arg2 返回-1
     * arg1 == arg2 返回0
     *
     * @param arg1
     * @param arg2
     * @return
     */
    public static int compare(BigDecimal arg1, BigDecimal arg2) {
        if (isEmpty(arg1) || isEmpty(arg2)) {
            throw new NullPointerException();
        }
        return arg1.compareTo(arg2);
    }
}
