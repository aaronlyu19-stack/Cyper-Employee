package cn.caijiajia.accountingoperation.common.constants.adjust;

import cn.caijiajia.accountingoperation.common.constants.IEnum;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @description: 调整范围-枚举
 * @author: xiajiyun
 * @createDate:
 */
public enum AdjustExceedEnum implements IEnum<String> {

    //
    O("O", "只查询逾期的分期"),
    U("U", "逾期计划及M0当期"),
    A("A", "全部"),
    ;
    private final String value;

    /**
     * 描述
     */
    private final String desc;


    AdjustExceedEnum(String value, String desc) {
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


    private static Map<String, AdjustExceedEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(AdjustExceedEnum.values())
                .forEach(demoEnum -> mappings.put(demoEnum.getValue(), demoEnum));

    }

    public static AdjustExceedEnum resolve(String accountBusinessCode) {
        return mappings.get(accountBusinessCode);
    }


    /**
     * 逾期计划调整或逾期及最近一期M0调整
     * @return
     */
    public static boolean isCanCurrentPlanAdjust(AdjustExceedEnum adjustExceedEnum){
        return O.matches(adjustExceedEnum) || U.matches(adjustExceedEnum);
    }

    /**
     * 可进行全部计划调整
     * @return
     */
    public static boolean isCanAllPlanAdjust(AdjustExceedEnum adjustExceedEnum){
        return A.matches(adjustExceedEnum);
    }

}
