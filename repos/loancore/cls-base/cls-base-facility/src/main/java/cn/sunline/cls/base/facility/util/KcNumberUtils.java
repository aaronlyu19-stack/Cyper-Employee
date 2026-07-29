package cn.sunline.cls.base.facility.util;

import java.math.BigDecimal;

import cn.sunline.cls.base.facility.constants.Constants;

public class KcNumberUtils extends org.apache.commons.lang3.math.NumberUtils {

    private static final  BigDecimal HUNDRED = new BigDecimal("100");

    KcNumberUtils() {
    }

    /**
     * * 100
     * @return
     */
    public static BigDecimal muti100(BigDecimal num){
        if (num==null) return null;
        return num.movePointRight(2).setScale(Constants.RESULT_SCALE);
    }

    /**
     * /100
     * @param num
     * @return
     */
    public static BigDecimal div100(BigDecimal num){
        if (num==null) return null;
        return num.movePointLeft(2).setScale(Constants.RESULT_SCALE,BigDecimal.ROUND_HALF_UP);
    }

    /**
     * *10000
     * @return
     */
    public static BigDecimal muti10000(BigDecimal num){
        if (num==null) return null;
        return num.movePointRight(4).setScale(Constants.RESULT_SCALE);
    }

    /**
     * /10000
     * @param num
     * @return
     */
    public static BigDecimal div10000(BigDecimal num){
        if (num==null) return null;
        return num.movePointLeft(4).setScale(Constants.RESULT_SCALE,BigDecimal.ROUND_HALF_UP);
    }

    public static boolean inRange(BigDecimal num, BigDecimal min, BigDecimal max) {
        return num.compareTo(min) >= 0 && num.compareTo(max) <= 0;
    }

    public static boolean inRange(int num, int min, int max) {
        return num >= min && num <= max;
    }

    public static boolean gtZero(BigDecimal num) {
        return num.compareTo(BigDecimal.ZERO) > 0;
    }

    public static boolean geZero(BigDecimal num) {
        return num.compareTo(BigDecimal.ZERO) >= 0;
    }

    public static boolean eqZero(BigDecimal num) {
        if (num==null) return true;
        return num.compareTo(BigDecimal.ZERO) == 0;
    }

    public static boolean neZero(BigDecimal num) {
        return !eqZero(num);
    }

    public static boolean ltZero(BigDecimal num) {
        return num.compareTo(BigDecimal.ZERO) < 0;
    }

    public static boolean leZero(BigDecimal num) {
        return num.compareTo(BigDecimal.ZERO) <= 0;
    }

    public static BigDecimal max(BigDecimal... nums) {
        if (nums != null && nums.length != 0) {
            BigDecimal max = nums[0];

            for(int i = 1; i < nums.length; ++i) {
                BigDecimal num = nums[i];
                if (num.compareTo(max) > 0) {
                    max = num;
                }
            }

            return max;
        } else {
            return null;
        }
    }

    public static BigDecimal min(BigDecimal... nums) {
        if (nums != null && nums.length != 0) {
            BigDecimal min = nums[0];

            for(int i = 1; i < nums.length; ++i) {
                BigDecimal num = nums[i];
                if (num.compareTo(min) < 0) {
                    min = num;
                }
            }

            return min;
        } else {
            return null;
        }
    }
    /**
	 * 
	 * @param size
	 * @return
	 */
	public static int preventDilatation(int size) {
		if (size >= 12) {
			return size * 2;
		}
		return 16;
	}
}
