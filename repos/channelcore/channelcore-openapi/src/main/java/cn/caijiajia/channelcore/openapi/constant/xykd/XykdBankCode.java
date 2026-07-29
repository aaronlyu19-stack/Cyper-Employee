package cn.caijiajia.channelcore.openapi.constant.xykd;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 渠道银行code
 */
@Getter
@AllArgsConstructor
public enum XykdBankCode {

    BOS("上海银行", "BOS"),
    CITIC("中信银行", "CITIC"),
    BOC("中国银行", "BOC"),
    BOCOM("交通银行", "COMM"),
    CEB("光大银行", "CEB"),
    CIB("兴业银行", "CIB"),
    ABC("农业银行", "ABC"),
    HXB("华夏银行", "HXB"),
    ICBC("工商银行", "ICBC"),
    PINGAN("平安银行", "SZPAB"),
    GDB("广发银行", "GDB"),
    CCB("建设银行", "CCB"),
    CMB("招商银行", "CMB"),
    CMBC("民生银行", "CMBC"),
    BCCB("北京银行", "BCCB"),
    SPDB("浦发银行", "SPDB"),
    PSBC("邮储银行", "PSBC"),
    COMM("交通银行", "COMM"),
    SZPAB("平安银行", "SZPAB");

    private final String name;
    private final String code;

    /**
     * 将字符串形式的银行代码转换成相应的编码
     * 如果输入的银行代码为空或者空白，则直接返回原字符串
     * 遍历枚举类XykdBankCode中的所有银行代码，检查是否与输入的code相匹配
     * 如果找到匹配的银行代码，则返回该银行代码对应的编码
     * 如果没有匹配的银行代码，则返回原输入的code
     *
     * @param code 需要转换的银行代码字符串
     * @return 转换后的银行编码或原字符串
     */
    public static String codeConvert(String code){
        // 如果code为空或者空白，则直接返回原字符串
        if(StringUtils.isBlank(code)){
            return code;
        }
        // 遍历枚举类XykdBankCode中的所有银行代码
        for (XykdBankCode bankCode : XykdBankCode.values()) {
            // 检查当前枚举值的name是否与输入的code相匹配
            if(bankCode.name().equals(code)){
                // 如果匹配，则返回该银行代码对应的编码
                return bankCode.getCode();
            }
        }
        // 如果没有匹配的银行代码，则返回原输入的code
        return code;
    }

    /**
     * 根据给定的名称和代码进行名称转换
     * 如果提供了名称，则直接返回名称；
     * 如果名称为空但代码不为空，则尝试根据代码找到对应的名称并返回；
     * 如果代码也为空，则直接返回空字符串
     *
     * @param name 需要转换的名称
     * @param code 与名称对应的代码
     * @return 转换后的名称
     */
    public static String nameConvert(String name,String code){
        // 如果名称不为空或代码为空，则直接返回名称
        if(StringUtils.isNotBlank(name) || StringUtils.isBlank(code)){
            return name;
        }
        // 遍历所有银行代码枚举值
        for (XykdBankCode bankCode : XykdBankCode.values()) {
            // 如果找到与代码匹配的枚举值，则返回对应的名称
            if(bankCode.name().equals(code)){
                return bankCode.getName();
            }
        }
        // 如果没有匹配的枚举值，则直接返回名称
        return name;
    }

}
