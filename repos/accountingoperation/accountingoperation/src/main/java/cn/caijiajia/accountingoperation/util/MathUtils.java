package cn.caijiajia.accountingoperation.util;

import com.github.pagehelper.util.StringUtil;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang.StringUtils;

import java.math.BigDecimal;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class MathUtils {

    /**
     * <p>Calculate the sum of the two integers, <code>null</code>
     * will be handled as 0.</p>
     *
     * <pre>
     * MathUtils.sum(1, 1)        =  2
     * MathUtils.sum(null, 1)     =  1
     * MathUtils.sum(null, null)  =  0
     * </pre>
     *
     * @param num1 The 1st number that need to calculate a sum
     * @param num2 The 2nd number that need to calculate a sum
     * @return Sum of two given numbers.
     */
    public static int sum(Integer num1, Integer num2) {

        if (num1 == null) {
            num1 = 0;
        }

        if (num2 == null) {
            num2 = 0;
        }

        return num1 + num2;
    }

    /**
     * <p>Calculate the sum of a group integers, <code>null</code>
     * will be handled as 0.</p>
     *
     * <pre>
     * MathUtils.sum(1, 1, 1)         =  3
     * MathUtils.sum(null, 1, 1)      =  2
     * MathUtils.sum(null, null)      =  0
     * </pre>
     *
     * @param nums A group of numbers
     * @return The sum of the group numbers
     */
    public static int sum(Integer... nums) {

        if (nums == null || nums.length == 0) {
            return 0;
        }

        int sum = 0;
        for (Integer num : nums) {
            sum += (num == null ? 0 : num);
        }

        return sum;
    }

    /**
     * 将 Integer 转换为 int，如果传入 null，则返回 0
     */
    public static int toInt(Integer num) {

        return num == null ? 0 : num;
    }

    public static int min(Integer num1, Integer num2){
        return BigDecimal.valueOf(num1).compareTo(new BigDecimal(num2)) == 1 ? num2 : num1;
    }

    /**
     * 元字符串转成Integer类型
     * 单位分
     * "10.00" 转成 1000分
     * "10" 转成 1000分
     *
     * @param amount
     * @return
     */
    public static Integer yuanStr2FenInteger(String yuan) {
        if (yuan == null) {
            return null;
        }
        if (yuan.contains(".")) {
            BigDecimal dy = new BigDecimal(yuan);
            return dy.multiply(new BigDecimal(100)).intValue();
        }
        return Integer.parseInt(yuan) * 100;
    }
    /**
     * 元字符串转成Integer类型
     * 单位分
     * "10.00" 转成 1000分
     * "10" 转成 1000分
     *
     * @param yuan
     * @return
     */
    public static int yuanStr2FenIntegerV2(String yuan) {
        if (StringUtils.isBlank(yuan)) {
            return 0;
        }
        if (yuan.contains(".")) {
            BigDecimal dy = new BigDecimal(yuan);
            return dy.multiply(new BigDecimal(100)).intValue();
        }
        return Integer.parseInt(yuan) * 100;
    }
}