package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.common.constants.TuominEnum;
import org.apache.commons.lang3.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WorkOrderCommonServiceTest {

    public static void main(String[] args) {
        String parameter = "1312345123";
        int length = StringUtils.length(parameter);
        String s = StringUtils.leftPad(StringUtils.right(parameter, 2), StringUtils.length(parameter), "*");
        String s1 = StringUtils.removeStart(StringUtils.leftPad(StringUtils.right(parameter, 2), StringUtils.length(parameter), "*"), "***");

        String concat = StringUtils.left(parameter, 4).concat(StringUtils.removeStart(StringUtils.leftPad(StringUtils.right(parameter, 2), StringUtils.length(parameter), "*"), "***"));
        System.out.println("concat = " + concat);

        String telnum = getStrWithTelnum("1sdfjsfjl13162358891safsaf11111111111111111");
        System.out.println("telnum = " + telnum);


    }

    public static String getStrWithTelnum(String param) {
        if (param == null || param.length() <= 0) {
            return null;
        }
        System.out.println("param = " + param);
        Pattern pattern = Pattern.compile("(1|861)([0-9])\\d{9}$*");
        Matcher matcher = pattern.matcher(param);
        StringBuilder bf = new StringBuilder();
        while (matcher.find()) {
            bf.append(matcher.group()).append(",");
        }
        int len = bf.length();
        if (len > 0) {
            bf.deleteCharAt(len - 1);
        }
        String[] split = bf.toString().split(",");
        if (StringUtils.isNotBlank(split[0])) {

            String replace = StringUtils.replace(param, split[0], desensitization(split[0], TuominEnum.MOBILE));
            System.out.println("replace = " + replace);
            return replace;
        }
        return param;
    }

    public static String desensitization(String parameter, TuominEnum tuominEnum) {

        if (StringUtils.isBlank(parameter)) {
            return parameter;
        }
        if (parameter.contains("**")) {
            return parameter;
        }
        switch (tuominEnum) {
            case MOBILE:
            case CARD_NO:
            case IDCARD:
                return StringUtils.left(parameter, 4).concat(StringUtils.removeStart(StringUtils.leftPad(StringUtils.right(parameter, 2), StringUtils.length(parameter), "*"), "***"));
            default:
                return parameter;
        }
    }
}