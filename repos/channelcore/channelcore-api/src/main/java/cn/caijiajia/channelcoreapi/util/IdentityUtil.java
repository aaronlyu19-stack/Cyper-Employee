package cn.caijiajia.channelcoreapi.util;

import cn.caijiajia.channelcoreapi.constants.credit.Gender;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;

/**
 * <pre>
 * 身份证相关工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/10
 */
public class IdentityUtil {


    /**
     * 从身份证号解析年龄
     *
     * @param idNo 身份证号
     * @return 年龄
     */
    public static Integer getAgeByIdNo(String idNo) {
        if (StringUtils.isBlank(idNo)) {
            return null;
        }
        String birthStr = idNo.substring(6, 14);
        LocalDate birthDate = LocalDate.parse(birthStr, DateTimeFormatter.ofPattern("yyyyMMdd"));
        LocalDate currentDate = LocalDate.now();
        return Period.between(birthDate, currentDate).getYears();
    }

    /**
     * 从身份证有效期解析开始和结束时间
     *
     * @param validDate 身份证有效期
     * @return 开始和结束时间键值对
     */
    public static Pair<String, String> getValidDatePair(String validDate) {
        if (StringUtils.isNotBlank(validDate) && validDate.contains("-")) {
            final String[] split = StringUtils.split(validDate, "-");
            if (split.length > 1) {
                final String validDateStart = StringUtils.trim(split[0]);
                final String validDateEnd = StringUtils.trim(split[1]);
                return Pair.of(validDateStart, validDateEnd);
            }
        }
        return null;
    }

    /**
     * 根据身份编号获取性别
     *
     * @param idCardNo 身份编号
     * @return 性别(M - 男 ， F - 女 ， N - 未知)
     */
    public static Gender getGenderByIdCard(String idCardNo) {
        String sCardNum = null;
        // 18位身份证号取倒数第二位
        if (idCardNo.length() == 18) {
            sCardNum = idCardNo.substring(16, 17);
        }
        // 15位身份证号取最后一位
        if (idCardNo.length() == 15) {
            sCardNum = idCardNo.substring(14, 15);
        }
        if (StringUtils.isNotBlank(sCardNum)) {
            if (Integer.parseInt(sCardNum) % 2 != 0) {
                return Gender.MALE;
            } else {
                return Gender.FEMALE;
            }
        }
        return null;
    }
}
