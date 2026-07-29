package cn.caijiajia.hbloandeal.util;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.hbloandeal.common.constants.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.constants.BankConstants;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;


/**
 * @ClassName MoneyUtil
 * @Description 金额处理
 * @Author wangzhenbin
 * @Date 2019/3/18 4:22 PM
 * @Version 1.0
 **/
public class MoneyUtil {

    private static final int MULTIPLE = 100;
    private static final String INTEGER_FORMAT = ",###";
    private static final String DOUBLE_FORMAT = ",###.##";

    private static DecimalFormat df = new DecimalFormat(",##0.00");


    public static void checkWholeHundred(String bank, Integer money) {
        if (BankConstants.QIHU_360.equals(bank) && (money % 10000 != 0)) {
            throw new CjjClientException(ErrorResponseConstants.MONEY_MUST_WHOLE_HUNDRED_CODE,
                    ErrorResponseConstants.MONEY_MUST_WHOLE_HUNDRED_MSG);
        }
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
        yuan = yuan.replace(",", "");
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

    public static Integer yuan2Fen(Double yuan) {
        if (yuan == null) {
            return null;
        }
        BigDecimal dy = new BigDecimal(String.valueOf(yuan));
        return dy.multiply(new BigDecimal(MULTIPLE)).intValue();
    }

    public static Integer fen2Yuan(Integer fen) {
        if (fen == null) {
            return null;
        }
        BigDecimal dy = new BigDecimal(fen);
        return dy.divide(new BigDecimal(MULTIPLE)).intValue();
    }

    /**
     * 格式化，添加千分隔符 ,保留两位小数
     *
     * @param fen 分
     * @return
     */
    public static String decimalFormatForYuan(Integer fen) {
        Double money;
        if (fen != null) {
            money = fen / 100d;
        } else {
            return "0.00";
        }
        if (money != null) {
            DecimalFormat decimalFormat = (DecimalFormat) DecimalFormat.getInstance();
            decimalFormat.applyPattern(",###.00");
            decimalFormat.setRoundingMode(RoundingMode.DOWN);
            String result = decimalFormat.format(money);
            if (result.startsWith(".")) {
                result = "0" + result;
            }
            return result;
        }
        return "0.00";
    }

    public static String decimalFormatForYuanWithSymbol(Integer fen) {
        return "¥" + decimalFormatForYuan(fen);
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
        if (money != null) {
            DecimalFormat decimalFormat = (DecimalFormat) DecimalFormat.getInstance();
            decimalFormat.applyPattern(INTEGER_FORMAT);
            decimalFormat.setRoundingMode(RoundingMode.DOWN);
            return decimalFormat.format(money);
        }
        return "";
    }

    public static BigDecimal fenInteger2YuanBigDecimal(Integer fen) {
        if (fen == null) {
            return null;
        }
        DecimalFormat df = new DecimalFormat("0.00");
        return new BigDecimal(df.format(Double.parseDouble(fen.toString()) / 100));
    }

    public static String decimalFormatFromFen(Integer fen) {
        BigDecimal yuan = fenInteger2YuanBigDecimal(fen);
        return df.format(yuan);
    }


    /**
     * 格式化，添加千分隔符
     *
     * @param money
     * @return
     */
    public static String decimalFormatWithYuan(Double money) {
        if (money != null) {
            DecimalFormat decimalFormat = (DecimalFormat) DecimalFormat.getInstance();
            decimalFormat.applyPattern(DOUBLE_FORMAT);
            decimalFormat.setRoundingMode(RoundingMode.DOWN);
            return decimalFormat.format(money);
        }
        return "";
    }

    /**
     * 格式化，添加千分隔符
     *
     * @return
     */
    public static String decimalFormatWithFen(Integer fen) {
        fen = fen2Yuan(fen);
        if (fen != null) {
            DecimalFormat decimalFormat = (DecimalFormat) DecimalFormat.getInstance();
            decimalFormat.applyPattern(DOUBLE_FORMAT);
            decimalFormat.setRoundingMode(RoundingMode.DOWN);
            return decimalFormat.format(fen);
        }
        return "";
    }

    /**
     * 取整元，角和分位置0
     *
     * @param fen
     * @return
     */
    public static Integer floorYuan(Integer fen) {
        if (null == fen) {
            return null;
        }
        if (100 > fen) {
            return 0;
        }
        return Integer.valueOf(fen.toString().substring(0, fen.toString().length() - 2)) * 100;
    }

    public static String fenInteger2YuanStr(Integer fen) {
        if (fen == null) {
            return null;
        }
        DecimalFormat df = new DecimalFormat("0.00");
        return new BigDecimal(df.format(Double.parseDouble(fen.toString()) / 100)).toString();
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
}
