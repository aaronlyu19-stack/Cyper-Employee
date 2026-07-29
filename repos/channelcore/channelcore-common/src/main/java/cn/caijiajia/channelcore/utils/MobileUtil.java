package cn.caijiajia.channelcore.utils;

import java.util.regex.Pattern;

public class MobileUtil {

    private static final String REGEX_MOBILE ="((\\+86|0086)?\\s*)((1[3-9])\\d{9})";

    /** 手机号校验*/
    public static boolean checkMobile(String mobile){
        return Pattern.matches(REGEX_MOBILE,mobile.replace(" ",""));
    }

}
