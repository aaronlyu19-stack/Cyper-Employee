package cn.caijiajia.channelcore.utils;

import cn.caijiajia.channelcore.constants.Constants;
import org.apache.commons.lang.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StringUtil {

    private static final String CN_PATTERN = "^[\\u4e00-\\u9fa5]+$";

    public static String createUnderline(int size) {
        StringBuilder underline = new StringBuilder();
        for (int i = 0; i < size; i++) {
            underline.append("_");
        }
        return underline.toString();
    }

    public static String desensitizationMobile(String mobile) {
        if (StringUtils.isBlank(mobile)) {
            return null;
        }
        return StringUtils.left(mobile, 3) + "****" + StringUtils.right(mobile, 4);
    }

    public static String desensitizationIdno(String idno) {
        if (StringUtils.isBlank(idno)) {
            return null;
        }
        return StringUtils.left(idno, 3) + "***********" + StringUtils.right(idno, 4);
    }

    public static String desensitizationName(String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }

        if (name.length() <= 2) {
            return StringUtils.left(name, 1) + "*";
        } else {
            Pattern pattern = Pattern.compile("[\\u4e00-\\u9fa5]");
            Matcher matcher = pattern.matcher(name.substring(1, name.length() - 1));
            String desensitizedName = matcher.replaceAll("*");
            return StringUtils.left(name, 1) + desensitizedName + StringUtils.right(name, 1);
        }

    }

    public static boolean isCN(String str){
        if(StringUtils.isNotBlank(str) && str.trim().matches(CN_PATTERN)){
            return true;
        }
        return false;
    }

    /**
     * 银行卡号脱敏处理
     * @param bankCardNo 原始银行卡号
     * @return 脱敏后的银行卡号，如：6222********1234
     */
    public static String desensitizationBankCard(String bankCardNo) {
        // 校验输入合法性
        if (StringUtils.isBlank(bankCardNo)) {
            return "";
        }

        // 移除可能存在的空格
        String cardNo = bankCardNo.replaceAll("\\s", "");

        // 银行卡号长度校验（标准卡号通常16-19位）
        int length = cardNo.length();
        if (length < 8) {
            // 长度不足8位直接返回（避免异常）
            return cardNo;
        }

        // 截取前四位和后四位
        String prefix = cardNo.substring(0, 4);
        String suffix = cardNo.substring(length - 4);

        // 计算中间需要替换的长度
        int maskLength = length - 8;

        // 生成中间的*字符串
        StringBuilder mask = new StringBuilder();
        for (int i = 0; i < maskLength; i++) {
            mask.append("*");
        }

        // 拼接结果
        return prefix + mask + suffix;
    }

}
