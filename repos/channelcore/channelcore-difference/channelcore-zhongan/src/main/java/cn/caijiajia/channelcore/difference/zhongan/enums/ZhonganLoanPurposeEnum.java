package cn.caijiajia.channelcore.difference.zhongan.enums;

public enum ZhonganLoanPurposeEnum {

    CODE_01("01", "房贷"), CODE_02("02", "车贷"), CODE_03("03", "消费贷"), CODE_04("04", "经营贷"),
    CODE_05("05", "现金贷"), CODE_06("06", "偿还信用卡"), CODE_07("07", "购物"), CODE_08("08", "流动性经营资金"), CODE_09("09", "个人日常消费"),
    CODE_10("10", "家电数码"), CODE_11("11", "旅游"), CODE_12("12", "教育"), CODE_13("13", "装修"), CODE_14("14", "医疗"), CODE_15("15", "租房"),
    CODE_16("16", "经营场所、设备支出"), CODE_99("99", "其他"),;
    private String code;

    private String desc;

    public String getCode() {
        return code;
    }

    void setCode(String code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    void setDesc(String desc) {
        this.desc = desc;
    }

    private ZhonganLoanPurposeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}