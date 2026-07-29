package cn.caijiajia.channelcore.difference.fql.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @description: 银行卡abbr枚举
 * @author: xiajiyun
 * @createDate: 2023-03-29 6:30 下午
 */
@Getter
@AllArgsConstructor
public enum FqlBankAbbrEnum {

    ICBC("工商银行", "icbc"),
    BOC("中国银行", "boc"),
    ABC("农业银行", "abc"),
    CMB("招商银行", "cmb"),
    CCB("建设银行", "ccb"),
    PINGAn("平安银行", "pingan"),
    POST("邮储银行", "post"),
    CEBB("光大银行", "cebb"),
    CIB("兴业银行", "cib"),
    ECITIc("中信银行", "ecitic"),
    CMBC("民生银行", "cmbc"),
    BOCO("交通银行", "boco"),
    GDB("广发银行", "gdb"),
    SPDB("浦发银行", "spdb"),
    HUAXIA_BANK("华夏银行", "huaxia_bank"),
    BANK_OF_BEIJING("北京银行", "bank_of_beijing"),
    BANK_OF_TIANJIN("天津银行", "bank_of_tianjin"),
    BANK_OF_SHANGHAi("上海银行", "bank_of_shanghai"),
    BANK_OF_NANJING("南京银行", "bank_of_nanjing"),
    BANK_OF_JIANGSU("江苏银行", "bank_of_jiangsu"),
    BANK_OF_HANGZHOU("杭州银行", "bank_of_hangzhou"),
    BANK_OF_NINGBO("宁波银行", "bank_of_ningbo"),
    BANK_OF_WENZHOU("温州银行", "bank_of_wenzhou"),
    QILU_BANK("齐鲁银行", "qilu_bank"),
    HKB("汉口银行", "hkb"),
    BANK_OF_CHANGSHA("长沙银行", "bank_of_changsha"),
    BANK_OF_GUANGZHOU("广州银行", "bank_of_guangzhou"),
    BANK_OF_CHONGQING("重庆银行", "bank_of_chongqing"),
    CHINA_ZHESHANG_BANK("浙商银行", "china_zheshang_bank"),
    CHINA_BOHAI_BANK("渤海银行", "china_bohai_bank"),
    CITI("花旗银行", "citi"),
    ;

    private String value;
    private String abbr;

    private static Map<String, FqlBankAbbrEnum> mappings = new HashMap<>();
    private static Map<String, FqlBankAbbrEnum> abbrMappings = new HashMap<>();

    static {
        Arrays.stream(FqlBankAbbrEnum.values())
                .forEach(anEnum -> mappings.put(anEnum.getValue(), anEnum));
        Arrays.stream(FqlBankAbbrEnum.values())
                .forEach(anEnum -> abbrMappings.put(anEnum.getAbbr(), anEnum));
    }

    public static FqlBankAbbrEnum resolve(String respChannelCoreCode) {
        return mappings.get(respChannelCoreCode);
    }

    public static FqlBankAbbrEnum resolveByAbbr(String abbr) {
        return abbrMappings.get(abbr);
    }
}
