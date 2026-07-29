package cn.caijiajia.hbloandeal.common.constant;
/**
 * 借款利率展示类型
 *
 * @author 郭永康
 * @date 2023/2/28 上午10:41
 */
public enum LendRateShowTypeEnum {

    NUMBER("小数展示"),
    PERCENT("百分比展示"),
    THOUSAND("千分比展示"),
    THOUSAND_MESSAGE("千元文案展示"),
    TEN_THOUSAND_MESSAGE("万元文案展示"),
    MESSAGE("纯文案展示");

    private String describe;

    LendRateShowTypeEnum(String describe) {
        this.describe = describe;
    }

    public String getDescribe() {
        return describe;
    }

    public void setDescribe(String describe) {
        this.describe = describe;
    }

    public static boolean numberSupport(String type){
        return NUMBER.name().equals(type);
    }

    public static boolean percentSupport(String type){
        return PERCENT.name().equals(type);
    }

    public static boolean thousandSupport(String type){
        return THOUSAND.name().equals(type);
    }

    public static boolean thousandMessageSupport(String type){
        return THOUSAND_MESSAGE.name().equals(type);
    }

    public static boolean tenThousandMessageSupport(String type){
        return TEN_THOUSAND_MESSAGE.name().equals(type);
    }

    public static boolean messageSupport(String type){
        return MESSAGE.name().equals(type);
    }

}
