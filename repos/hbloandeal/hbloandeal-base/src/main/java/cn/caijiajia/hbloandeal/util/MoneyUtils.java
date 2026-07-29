package cn.caijiajia.hbloandeal.util;

import cn.caijiajia.hbloandeal.common.constant.LendRateShowTypeEnum;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;


/**
 * @author chenxinxin
 */
public class MoneyUtils {
    private static final int MULTIPLE = 100;
    private static final String INTEGER_FORMAT = ",###";
    private static final String DOUBLE_FORMAT = ",###.##";
    public static final String PERCENT = "%";

    public static final String NUMBER_SUPPORT = "number";

    public static final String PERCENT_SUPPORT = "percent";

    public static final String THOUSAND_SUPPORT = "thousand";

    private static DecimalFormat df = new DecimalFormat(",##0.00");


    public static Integer test() {
        return null;
    }

    /**
     * 元字符串转成Integer类型
     * 单位分
     * "10.00" 转成 1000分
     * "10" 转成 1000分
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

    public static Integer yuan2Fen(Integer yuan) {
        if (yuan == null) {
            return null;
        }
        BigDecimal dy = new BigDecimal(yuan);
        return dy.multiply(new BigDecimal(MULTIPLE)).intValue();
    }

    public static void main(String[] args) {
        System.out.println(fen2Yuan(31289));
    }


    public static Integer yuanDecimal2FenInteger(BigDecimal d) {
        if (d == null) {
            return null;
        }
        return d.multiply(new BigDecimal(MULTIPLE)).intValue();
    }


    public static Integer fen2Yuan(Integer fen) {
        if (fen == null) {
            return null;
        }
        BigDecimal dy = new BigDecimal(fen);
        return dy.divide(new BigDecimal(MULTIPLE)).intValue();
    }

    public static String fen2YuanWithFormat(Integer fen) {
        return decimalFormat(fen2Yuan(fen));
    }

    /**
     * 格式化，添加千分隔符
     *
     * @param money
     * @return
     */
    public static String decimalFormat(Integer money) {
        String decimalFormat = getDecimalString(money, INTEGER_FORMAT);
        if (decimalFormat != null) {
            return decimalFormat;
        }
        return "";
    }

    private static String getDecimalString(Integer money, String integerFormat) {
        if (money != null) {
            DecimalFormat decimalFormat = (DecimalFormat) DecimalFormat.getInstance();
            decimalFormat.applyPattern(integerFormat);
            decimalFormat.setRoundingMode(RoundingMode.DOWN);
            return decimalFormat.format(money);
        }
        return null;
    }

    public static BigDecimal fenInteger2YuanBigDecimal(Integer fen) {
        if (fen == null) {
            return null;
        }
        DecimalFormat df = new DecimalFormat("0.00");
        return new BigDecimal(df.format(Double.parseDouble(fen.toString()) / 100));
    }

    public static String fenInteger2YuanStrWithSymbol(Integer fen) {
        if (fen == null) {
            return null;
        }
        DecimalFormat df = new DecimalFormat("0.00");
        return "￥ " + new BigDecimal(df.format(Double.parseDouble(fen.toString()) / 100)).toString();
    }

    public static String fenInteger2YuanStr(Integer fen) {
        if (fen == null) {
            return null;
        }
        DecimalFormat df = new DecimalFormat("0.00");
        return new BigDecimal(df.format(Double.parseDouble(fen.toString()) / 100)).toString();
    }

    /**
     * 格式化，添加千分隔符
     *
     * @param money
     * @return
     */
    public static String decimalFormatWithYuan(Integer money) {
        String decimalFormat = getDecimalString(money, DOUBLE_FORMAT);
        if (decimalFormat != null) {
            return decimalFormat;
        }
        return "";
    }

    /**
     * 格式化元，将小数点之后的00去掉 将100.00格式化成100 ,如果100.10 这种不格式化
     *
     * @param yuan
     * @return
     */
    public static String formatWithYuanNoPoint(String yuan) {
        if (StringUtils.isNotEmpty(yuan) && (yuan.endsWith(".00") || yuan.endsWith(".0"))) {
            return yuan.substring(0, yuan.indexOf("."));
        }
        return yuan;
    }

    /**
     * 客户端显示
     * 18800 -> 188
     * 18801 -> 188.01
     *
     * @param amount
     * @return
     */
    public static String clientShowAmount(Integer amount) {
        if (amount == null) {
            return "";
        }

        BigDecimal b = BigDecimal.valueOf(amount / 100.0);
        if (new BigDecimal(b.intValue()).compareTo(b) == 0) {
            return formatWithYuanNoPoint(b.toString());
        } else {
            return b.setScale(2, BigDecimal.ROUND_HALF_UP).toString();
        }
    }

    /**
     * 客户端显示
     * 18800 -> ￥188
     * 18801 -> ￥188.01
     *
     * @param amount
     * @return
     */
    public static String clientShowAmountWithSymbol(Integer amount) {
        if (amount == null) {
            return "";
        }

        BigDecimal b = BigDecimal.valueOf(amount / 100);
        if (new BigDecimal(b.intValue()).compareTo(b) == 0) {
            return "￥ " + formatWithYuanNoPoint(b.toString());
        } else {
            return "￥ " + b.setScale(2, BigDecimal.ROUND_HALF_UP).toString();
        }
    }

    public static String getPersentString(BigDecimal bd) {
        return bd.multiply(new BigDecimal(100)).setScale(2, RoundingMode.HALF_UP) + PERCENT;
    }

    /**
     * BigDecimal 转 int，int 分转元
     */
    public static String bigDecimalToIntYuan(BigDecimal bigDecimal){
        int result =  bigDecimal.setScale(0, BigDecimal.ROUND_HALF_UP).intValue();
        return fenInteger2YuanStr(result);
    }

    /**
     * BigDecimal 转 int，int 分转元
     */
    public static Integer bigDecimalToInt(BigDecimal bigDecimal){
        return bigDecimal.setScale(0, BigDecimal.ROUND_HALF_UP).intValue();
    }

}
