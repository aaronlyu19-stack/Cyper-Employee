package cn.caijiajia.channelcore.difference.skzx.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 银行编号
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/1
 */
@Getter
@AllArgsConstructor
public enum BankCode {

    /**
     * 中国银行
     */
    BOC("0001", "中国银行"),
    /**
     * 农业银行
     */
    ABC("0002", "农业银行"),
    /**
     * 工商银行
     */
    ICBC("0003", "工商银行"),
    /**
     * 建设银行
     */
    CCB("0004", "建设银行"),
    /**
     * 交通银行
     */
    BOCOM("0005", "交通银行"),
    /**
     * 光大银行
     */
    CEB("0006", "光大银行"),
    /**
     * 民生银行
     */
    CMBC("0007", "民生银行"),
    /**
     * 平安银行
     */
    PINGAN("0008", "平安银行"),
    /**
     * 邮储银行
     */
    PSBC("0009", "邮储银行"),
    /**
     * 广发银行
     */
    GDB("0010", "广发银行"),
    /**
     * 中信银行
     */
    CITIC("0011", "中信银行"),
    /**
     * 华夏银行
     */
    HXB("0012", "华夏银行"),
    /**
     * 浦发银行
     */
    SPDB("0013", "浦发银行"),
    /**
     * 兴业银行
     */
    CIB("0014", "兴业银行"),
    /**
     * 招商银行
     */
    CMB("0015", "招商银行"),
    /**
     * 杭州银行
     */
    HANGZHOU("0017", "杭州银行"),
    /**
     * 上海银行
     */
    BOS("0018", "上海银行"),
    /**
     * 北京银行
     */
    BCCB("0019", "北京银行"),

    ;

    private final String code;
    private final String name;


    public static String valueFrom(String code) {
        return Arrays.stream(BankCode.values())
                .filter(relationShip -> relationShip.getCode().equals(code))
                .map(BankCode::name)
                .findFirst()
                .orElse(null);
    }
}
