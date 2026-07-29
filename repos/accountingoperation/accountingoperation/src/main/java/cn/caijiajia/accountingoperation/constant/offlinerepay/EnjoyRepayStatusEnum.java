package cn.caijiajia.accountingoperation.constant.offlinerepay;

import cn.caijiajia.accountingoperation.common.constants.IEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.OverDueStatusEnum;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @description: 还享花-还款状态枚举
 * @author: xiajiyun
 * @createDate:
 */
public enum EnjoyRepayStatusEnum implements IEnum<String> {

    // OVERDUE-逾期、STILL-待还，LOCK-锁单
    OVERDUE("OVERDUE", "逾期"),
    STILL("STILL", "待还"),
    LOCK("LOCK", "还款处理中"),
    ;
    private final String value;
    private final String desc;


    EnjoyRepayStatusEnum(String value, String desc) {
        this.value = value;
        this.desc = desc;
    }


    @Override
    public String toString() {
        return super.toString();
    }

    @Override
    public String getDesc() {
        return desc;
    }

    @Override
    public String getValue() {
        return value;
    }


    @Override
    public boolean matches(String value) {
        if (null == value) {
            return false;
        }
        return Objects.equals(value, getValue());
    }

    @Override
    public boolean matches(IEnum<String> valueBean) {
        if (null == valueBean) {
            return false;
        }
        return matches(valueBean.getValue());
    }


    private static Map<String, EnjoyRepayStatusEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(EnjoyRepayStatusEnum.values())
                .forEach(demoEnum -> mappings.put(demoEnum.getValue(), demoEnum));

    }

    public static EnjoyRepayStatusEnum resolve(String accountBusinessCode) {
        return mappings.get(accountBusinessCode);
    }



}
