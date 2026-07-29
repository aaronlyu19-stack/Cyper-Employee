package cn.caijiajia.fundcore.enums;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import org.apache.commons.lang3.StringUtils;

public enum ComponentsEnum {
    PRINCIPAL("本金", "StagePlan.principal"),
    FEE("利息", "StagePlan.fee"),
    INTEREST("罚息", "StagePlan.interest"),
    WARRANTY_FEE("担保费", "StagePlanAmount.warrantyFee"),
    LATE_FEE("滞纳金", "StagePlan.lateFee"),
    MERCHANT_FEE("服务费", "StagePlanAmount.merchantFee"),
    EARLY_SETTLE_FEE("提前结清手续费", "StagePlanAmount.prepaymentFee"),
    AMOUNT("总额", "StagePlan.amount");

    private final String desc;
    private final String fullQualifiedName;
    private final String domainName;
    private final String valName;
    private final String valLeftName;
    private final String cutDayValName;
    private final String cutDayLeftValName;

    private ComponentsEnum(String desc, String fullQualifiedName) {
        String[] strings = (String[]) Iterables.toArray(Splitter.on('.').split(fullQualifiedName), String.class);
        String domainName = strings[0];
        String valName = strings[1];
        String capitalizeValName = StringUtils.capitalize(valName);
        String valLeftName = "left" + capitalizeValName;
        String cutDayValName = "cutDay" + capitalizeValName;
        String cutDayLeftValName = "cutDayLeft" + capitalizeValName;
        if ("StagePlan.principal".equals(fullQualifiedName)) {
            valName = "principle";
        }

        this.desc = desc;
        this.fullQualifiedName = fullQualifiedName;
        this.domainName = domainName;
        this.valName = valName;
        this.valLeftName = valLeftName;
        this.cutDayValName = cutDayValName;
        this.cutDayLeftValName = cutDayLeftValName;
    }

    public String getDesc() {
        return this.desc;
    }

    public String getFullQualifiedName() {
        return this.fullQualifiedName;
    }

    public String getDomainName() {
        return this.domainName;
    }

    public String getValName() {
        return this.valName;
    }

    public String getValLeftName() {
        return this.valLeftName;
    }

    public String getCutDayValName() {
        return this.cutDayValName;
    }

    public String getCutDayLeftValName() {
        return this.cutDayLeftValName;
    }

    private ComponentsEnum(String desc, String fullQualifiedName, String domainName, String valName, String valLeftName, String cutDayValName, String cutDayLeftValName) {
        this.desc = desc;
        this.fullQualifiedName = fullQualifiedName;
        this.domainName = domainName;
        this.valName = valName;
        this.valLeftName = valLeftName;
        this.cutDayValName = cutDayValName;
        this.cutDayLeftValName = cutDayLeftValName;
    }

    public static class Constants {
        public static final String STAGE_PLAN_PRINCIPAL_TYPO_NAME = "principle";
        public static final String STAGE_PLAN_PRINCIPAL = "StagePlan.principal";

        public Constants() {
        }
    }
}
