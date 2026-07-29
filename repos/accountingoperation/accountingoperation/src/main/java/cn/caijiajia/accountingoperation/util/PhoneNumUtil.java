package cn.caijiajia.accountingoperation.util;

import cn.caijiajia.accountingoperation.constant.Constants;

import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 手机号工具类
 * create by fuxiaofei
 * at 2021/9/9 3:12 下午
 */
public class PhoneNumUtil {

    /**
     * 从字符串里进行手机号匹配
     * @param str       字符串
     * @return  手机号/空
     */
    public static String matchPhone(String str) {
        if (StringUtils.isBlank(str)) {
            return Constants.EMPTY;
        }
        List<Character> numData = Lists.newArrayList('0', '1', '2', '3', '4', '5', '6', '7', '8', '9');
        StringBuilder builder = new StringBuilder("");
        for (int i = 0; i < str.length(); i++) {
            if (numData.contains(str.charAt(i))) {
                builder.append(str.charAt(i));
            } else if (str.charAt(i) != ' ') {
                builder.append(Constants.COMMA);
            }
        }
        String[] data = builder.toString().split(Constants.COMMA);
        if (data.length == 0) {
            return Constants.EMPTY;
        }
        for (String item : data) {
            if (StringUtils.isNotBlank(item) && item.length() == 11) {
                return item;
            }
        }
        return Constants.EMPTY;
    }

    public static String matchPhoneV2(String str) {
        if (StringUtils.isBlank(str)) {
            return Constants.EMPTY;
        }
        List<Character> numData = Lists.newArrayList('0', '1', '2', '3', '4', '5', '6', '7', '8', '9');
        StringBuilder builder = new StringBuilder("");
        for (int i = 0; i < str.length(); i++) {
            if (numData.contains(str.charAt(i))) {
                builder.append(str.charAt(i));
            } else if (str.charAt(i) != ' ') {
                builder.append(Constants.COMMA);
            }
        }
        String[] data = builder.toString().split(Constants.COMMA);
        if (data.length == 0) {
            return Constants.EMPTY;
        }
        for (String item : data) {
            if (StringUtils.isNotBlank(item) && item.length() >= 11) {
                if(item.length() == 11){
                    return item;
                }
                // 如果超过11位,保留前面11位
                return item.substring(0, 11);
            }
        }
        return Constants.EMPTY;
    }

    public static boolean isPhone(String tel){
        if(StringUtils.isBlank(tel)){
            return false;
        }
        Pattern p = Pattern.compile("^1[3-9]\\d{9}$");
        Matcher m = p.matcher(tel);
        return m.matches();
    }

}
