package cn.caijiajia.channelcore.openapi.constant.msxj;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 银行编码
 *
 * @author wuxiaoxing
 * @date 2024/5/30 11:36
 */
@Getter
@AllArgsConstructor
public enum MsxjBankCode {

    BOS("0317", "上海银行"),
    CITIC("0302", "中信银行"),
    BOC("0104", "中国银行"),
    BOCOM("0301", "交通银行"),
    CEB("0303", "光大银行"),
    CIB("0309", "兴业银行"),
    ABC("0103", "农业银行"),
    HXB("0304", "华夏银行"),
    ICBC("0102", "工商银行"),
    PINGAN("0783", "平安银行"),
    GDB("0306", "广发银行"),
    CCB("0105", "建设银行"),
    CMB("0308", "招商银行"),
    CMBC("0305", "民生银行"),
    BCCB("0403", "北京银行"),
    SPDB("0310", "浦发银行"),
    PSBC("0100", "邮储银行");


    private final String code;
    private final String msg;
}
