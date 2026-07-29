package cn.caijiajia.accountingoperation.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;

/**
 * Created by zhangrong on 17/2/28.
 *
 * @see cn.caijiajia.loanutil.enums.BusinessTypeEnum
 */
@Getter
@AllArgsConstructor
public enum BusinessTypeEnum {
    CREDIT_TRANSACTION("白条分期"),
    BALANCE_TRANSFER("消费分期"),
    CASH("现金贷"),
    FOCUS_LOAN_CORE("小贷核心"),
    RONG360_BT("融360"),
    FANLI_BT("返利"),
    TRAFFIC_TRANSFER("导流"),
    U51_BT("51信用卡"),
    ZHAOLIAN_BT("招联"),
    TT_CASH("现金贷"),
    HUGE_LOAN("大额贷"),
    JXD("急现"),
    ENJOY_PAY("还享花"),
    HB_IMPREST("备用金"),
    BUSINESS_LOAN("经营贷"),
    FUN_PAY("快乐付"),
    API_ASSET("资产接入"),
    ;

    private final String description;
    public static final String DEFAULT_PRODUCT_HB = "还呗";

    public String getDescription() {
        return description;
    }

    public static String descriptionFrom(String typeToSearch) {
        return descriptionFrom(safeValueOf(typeToSearch));
    }

    public static String descriptionFrom(BusinessTypeEnum typeEnum) {
        if (typeEnum == null) {
            // 和以前默认是现金贷的逻辑一致
            return CASH.description;
        }
        return typeEnum.description;
    }

    public static BusinessTypeEnum safeValueOf(String typeToSearch) {
        return EnumUtils.getEnum(BusinessTypeEnum.class, typeToSearch);
    }

    public static String productNameFrom(String typeToSearch) {
        return productNameFrom(safeValueOf(typeToSearch));
    }

    /**
     * 产品名称当前只需要区分这三种
     * 融360,返利,还呗
     */
    @SuppressWarnings("EnumSwitchStatementWhichMissesCases")
    public static String productNameFrom(BusinessTypeEnum typeEnum) {
        if (typeEnum == null) {
            return DEFAULT_PRODUCT_HB;
        }
        switch (typeEnum) {
            case RONG360_BT:
            case FANLI_BT:
                return typeEnum.description;
            case JXD:
                return typeEnum.description;
            default:
                return DEFAULT_PRODUCT_HB;
        }
    }

    /**
     * 获取枚举名称描述
     * @param str
     * @return
     */
    public static String getDescription(String str){
        if(StringUtils.isBlank(str)){
            return null;
        }
        BusinessTypeEnum businessTypeEnum = safeValueOf(str);
        if(businessTypeEnum == null){
            return null;
        }
        return businessTypeEnum.getDescription();
    }


}
