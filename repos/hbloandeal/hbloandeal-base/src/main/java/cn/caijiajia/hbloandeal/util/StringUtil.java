package cn.caijiajia.hbloandeal.util;

import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static java.util.regex.Pattern.compile;

public class StringUtil {

    private static final String REG_EXPRESS = "\\$\\{(.*?)\\}";

    public static String nameHide(String name) {
        if (isNullOrEmpty(name) || name.length() == 1) {
            return name;
        }
        String hide = name.substring(1, name.length());
        StringBuilder hideStr = new StringBuilder();
        hideStr.append("*");
        for (int i = 2; i < name.length(); i++) {
            hideStr.append("*");
        }
        return name.replace(hide, hideStr);
    }

    public static String cardHide(String cardNo) {
        if (isNullOrEmpty(cardNo) || cardNo.length() < 11) {
            return cardNo;
        }
        String hide = cardNo.substring(6, cardNo.length() - 4);
        StringBuilder hideStr = new StringBuilder();
        hideStr.append("*");
        for (int i = 0; i < hide.length(); i++) {
            hideStr.append("*");
        }
        return cardNo.replace(hide, hideStr);
    }


    /**
     * 手机号脱敏 前三后四
     * @param mobile 手机号
     * @return 脱敏后手机号
     */
    public static String mobileHide(String mobile){
        if (isNullOrEmpty(mobile) || mobile.length() < 11) {
            return mobile;
        }
        String hide = mobile.substring(3, mobile.length() - 4);
        StringBuilder hideStr = new StringBuilder();
        hideStr.append("*");
        for (int i = 0; i < hide.length(); i++) {
            hideStr.append("*");
        }
        return mobile.replace(hide, hideStr);
    }

    /**
     * 验证字符串是否为null或空字符串
     *
     * @param value 要验证的字符串
     * @return 验证结果，字符串为null或空字符串，返回true，否则返回false
     */
    public static boolean isNullOrEmpty(String value) {
        if (value == null) {
            return true;
        }
        if ("".equals(value)) {
            return true;
        }
        return false;
    }

    /**
     * 验证字符串是否为null或空字符串
     *
     * @param value 要验证的字符串
     * @return 验证结果，字符串为null或空字符串，返回true，否则返回false
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !"".equals(value);
    }

    /**
     * 验证字符串是否为null 或 空字符串 或 为"null"
     *
     * @param value 要验证的字符串
     * @return 验证结果，字符串为null或空字符串，返回true，否则返回false
     */
    public static boolean isNotEmptyAndString(String value) {
        return value != null && !"".equals(value) && !"null".equals(value);
    }

    public static String IntegerToString(Integer value) {
        return value == null ? "" : String.valueOf(value);
    }

    public static String getFormatFeeRate(List<JSONObject> feeRates) {
        BigDecimal minDayFeeRate = BigDecimal.valueOf(Float.MAX_VALUE);
        for (JSONObject jsonObject : feeRates) {
            BigDecimal feeValue = (BigDecimal) jsonObject.get("feeRate");
            if (feeValue.compareTo(minDayFeeRate) < 0) {
                minDayFeeRate = feeValue;
            }

        }
        BigDecimal fee = minDayFeeRate.multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP);
        return fee + "%";
    }

    /**
     * 获取卡尾号
     *
     * @param cardNo 尾号
     * @param size   尾号长度
     * @return
     */
    public static String getCardTailNumber(String cardNo, int size) {
        if (cardNo != null && !"".equals(cardNo) && cardNo.length() >= size) {
            return cardNo.substring(cardNo.length() - size, cardNo.length());
        }
        return null;
    }

    /**
     * 身份证脱敏 保留前3后4
     *
     * @param identificationNo
     * @return
     */
    public static String identificationNoHide(String identificationNo) {
        if (isNullOrEmpty(identificationNo) || identificationNo.length() < 18) {
            return identificationNo;
        }
        String hide = identificationNo.substring(6, identificationNo.length() - 4);
        StringBuilder hideStr = new StringBuilder();
        hideStr.append("*");
        for (int i = 0; i < hide.length(); i++) {
            hideStr.append("*");
        }
        return identificationNo.replace(hide, hideStr);
    }

    /**
     * 卡号脱敏，保留最后几位
     *
     * @param cardNo
     * @param size
     * @return
     */
    public static String cardHide(String cardNo, int size) {
        if (isNullOrEmpty(cardNo) || cardNo.length() < 9) {
            return cardNo;
        }
        String hide = cardNo.substring(0, cardNo.length() - size);
        StringBuilder hideStr = new StringBuilder();
        hideStr.append("*");
        for (int i = 0; i < hide.length(); i++) {
            hideStr.append("*");
        }
        return cardNo.replace(hide, hideStr);
    }

    /**
     * 身份证号验证
     *
     * @param idCard 身份证号
     */
    public static boolean isIdNo(String idCard) {
        if (idCard.length() == 15) {
            Pattern pattern15 = Pattern.compile("/^[1-9]\\d{7}((0\\d)|(1[0-2]))(([0|1|2]\\d)|3[0-1])\\d{3}$/");
            Matcher matcher15 = pattern15.matcher(idCard);
            if (matcher15.matches()) {
                return true;
            }
        } else if (idCard.length() == 18) {
            Pattern pattern18 = Pattern.compile("^(\\d{6})(19|20)(\\d{2})(1[0-2]|0[1-9])(0[1-9]|[1-2][0-9]|3[0-1])(\\d{3})(\\d|X|x)?$");
            Matcher matcher18 = pattern18.matcher(idCard);
            if (matcher18.matches()) {
                return true;
            }
        }
        return false;
    }

    public static String convertParamStr(String string, Map params) {
        Pattern pattern = Pattern.compile(REG_EXPRESS);
        Matcher matcher = pattern.matcher(string);
        while (matcher.find()) {
            String replaceName = "\\$\\{" + matcher.group(1) + "\\}";
            String replaceStr = (String) params.get(matcher.group(1));
            string = string.replaceAll(replaceName, replaceStr);
        }
        return string;
    }

    /**
     * 获取邮箱后缀
     *
     * @param email
     * @return
     */
    public static String getEmailSuffix(String email) {
        if (isNotEmpty(email) && email.contains("@")) {
            return email.substring(email.lastIndexOf("@"), email.length());
        }
        return null;
    }

    /**
     * 将List转换为String
     *
     * @param list
     * @return
     */
    public static String convertListToString(List<String> list) {
        StringBuilder stringBuilder = new StringBuilder();
        if (CollectionUtils.isEmpty(list)) {
            return "";
        }
        for (String str : list) {
            stringBuilder.append(str);
            stringBuilder.append(",");
        }
        return stringBuilder.substring(0, stringBuilder.length() - 1);
    }

    /**
     * 通过身份证号判断性别: 性别 0：女 1：男
     *
     * @param idNo
     * @return
     */
    public static Integer getSexByIdNo(String idNo) {
        if (StringUtils.isEmpty(idNo)) {
            return 1;
        }

        return Integer.valueOf(idNo.substring(16, 17)) % 2;
    }

    /**
     * 通过身份证获取出生年月
     *
     * @param idNo
     * @return
     */
    public static Date getBirthdayByIdNo(String idNo) {
        if (StringUtils.isEmpty(idNo)) {
            return null;
        }
        return DateUtil.convert2Date(getBirthdayStrByIdNo(idNo), DateUtil.DATE_FORMAT_WITH_HYPHEN);
    }

    /**
     * 通过身份证获取出生年月str
     *
     * @param idNo
     * @return
     */
    public static String getBirthdayStrByIdNo(String idNo) {
        if (StringUtils.isEmpty(idNo)) {
            return null;
        }

        return idNo.substring(6, 10) + "-" + idNo.substring(10, 12) + "-" + idNo.substring(12, 14);
    }

    /**
     * 字符串脱敏
     *
     * @param str
     * @param front  前面保留个数
     * @param behind 后面保留个数
     * @return
     */
    public static String stringHide(String str, int front, int behind) {
        if (isNullOrEmpty(str) || str.length() < (front + behind)) {
            return str;
        }
        String hide = str.substring(front, str.length() - behind);
        StringBuilder hideStr = new StringBuilder();
        hideStr.append("*");
        for (int i = 0; i < hide.length(); i++) {
            hideStr.append("*");
        }
        return str.replace(hide, hideStr);
    }

    /**
     * 保证入参为null时为空字符串
     *
     * @param obj 要验证的字符串
     * @return 验证结果，为null返回空字符串，否则返回obj.toString()
     */
    public static String isNotEmptyToString(Object obj) {
        if (obj == null) {
            return "";
        } else {
            return obj.toString();
        }

    }

    /**
     * 富文本构造
     *
     * @param content  文本内容
     * @param fontSize 字号
     * @param color    色号
     * @param newLine  true 将在末尾增加换行符
     * @return
     */
    public static String colorfulTextBuild(String content, String fontSize, String color, boolean newLine) {
        return String.format("<font size='%1$s' color='%2$s' >%3$s</font>", fontSize, color, content) + (newLine ? "<br />" : "");
    }

    /**
     * 向给定url后增加指定的参数；
     *
     * @param url    地址；
     * @param params 参数；
     * @return 返回带参数的url；
     */
    public static String addParamsForUrl(String url, Map<String, String> params) {
        Preconditions.checkNotNull(url, "url不能为空；");

        List<Map.Entry<String, String>> collect;
        if (CollectionUtils.isEmpty(params)) {
            return url;
        } else {
            collect = params.entrySet().stream().filter(e -> org.apache.commons.lang3.StringUtils.isNotBlank(e.getKey())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(collect)) {
                return url;
            }
        }

        StringBuilder sb = new StringBuilder(url);
        if (url.contains("?")) {
            sb.append("&");
        } else {
            sb.append("?");
        }

        collect.forEach(e -> {
            String key = e.getKey();
            String value = e.getValue();
            if (value != null) {
                try {
                    value = URLEncoder.encode(value, "UTF-8");
                } catch (UnsupportedEncodingException ex) {
                    ex.printStackTrace();
                }
                sb.append(key).append("=").append(value).append("&");
            }
        });

        String s = sb.toString();
        return s.substring(0, s.length() - 1);
    }

    public static String addParamsForUrl(String url, String key, String value) {
        HashMap<String, String> map = new HashMap<>();
        map.put(key, value);
        return addParamsForUrl(url, map);
    }


    /**
     * 把阿拉伯数字转换为罗马数字
     *
     * @param number 数字
     * @return String 罗马数字
     */
    public static String convertIntToRoman(int number) {
        StringBuilder sb = new StringBuilder();
        int[] aArray = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] rArray = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
        if (number < 1 || number > 3999) {
            sb.append("-1");
        } else {
            for (int i = 0; i < aArray.length; i++) {
                while (number >= aArray[i]) {
                    sb.append(rArray[i]);
                    number -= aArray[i];
                }
            }
        }
        return sb.toString();
    }

    /**
     * 处理字符串长度
     *
     * @param reasonDesc 异常原因
     * @return 处理后的异常原因
     */
    public static String subString(String reasonDesc) {
        if (StringUtil.isNullOrEmpty(reasonDesc)) {
            return null;
        }
        int maxLen = 50;
        if (reasonDesc.length() > maxLen) {
            int len = reasonDesc.length();
            reasonDesc = reasonDesc.substring(0, (maxLen / 2) - 3) + "..." + reasonDesc.substring(len - (maxLen / 2), len);
        }
        return reasonDesc;
    }

    public static boolean compileEmail(String email) {
        return compile("[\\w!#$%&'*+/=?^_`{|}~-]+(?:\\.[\\w!#$%&'*+/=?^_`{|}~-]+)*@(?:[\\w](?:[\\w-]*[\\w])?\\.)+[\\w](?:[\\w-]*[\\w])?").matcher(email).matches();
    }
}
