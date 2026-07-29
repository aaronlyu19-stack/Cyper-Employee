package cn.caijiajia.feecalculator.common.constant;

/**
 * 产品工厂入账顺序枚举
 */
public enum OrderedItemEnum {
    PRINCIPAL("PRINCIPAL|本金"),
    INTEREST("INTEREST|利息"),
    GUARANTEE_FEE("GUARANTEE_FEE|担保费"),
    ADV_SETTLE_FEE("ADV_SETTLE_FEE|提前结清手续费"),
    LATE_FEE("LATE_FEE|违约金"),
    PENALTY("PENALTY|罚息");
    private String desc;
    OrderedItemEnum(String desc){
        this.desc = desc;
    }

    public String getDesc() {
        return this.desc;
    }
}
