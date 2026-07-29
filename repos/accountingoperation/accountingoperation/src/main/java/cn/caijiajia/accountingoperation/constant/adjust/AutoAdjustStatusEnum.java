package cn.caijiajia.accountingoperation.constant.adjust;

import cn.caijiajia.accountingoperation.common.constants.IEnum;
import com.google.common.collect.Lists;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: 自动调增状态-枚举
 * @author: xiajiyun
 */
public enum AutoAdjustStatusEnum implements IEnum<String> {

    // 自动调增状态：INIT-初始化，REPAY_SUCCESS-约定期内还款成功，PART_SUCCESS-部分分期系统自动调增成功，SUCCESS-系统自动调增成功，FAIL-系统自动调增失败
    INIT("INIT", "初始化", false),
    REPAY_SUCCESS("REPAY_SUCCESS", "约定期内还款成功", true),
    PART_SUCCESS("PART_SUCCESS", "部分分期系统自动调增成功", true),
    SUCCESS("SUCCESS", "系统自动调增成功", true),
    FAIL("FAIL", "系统自动调增失败", true),
    ;
    private final String value;
    private final String desc;
    // 是否终态
    private final Boolean isFinal;

    AutoAdjustStatusEnum(String value, String desc, Boolean isFinal) {
        this.value = value;
        this.desc = desc;
        this.isFinal = isFinal;
    }

    public Boolean getFinal() {
        return isFinal;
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


    private static Map<String, AutoAdjustStatusEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(AutoAdjustStatusEnum.values())
                .forEach(demoEnum -> mappings.put(demoEnum.getValue(), demoEnum));

    }

    public static AutoAdjustStatusEnum resolve(String accountBusinessCode) {
        return mappings.get(accountBusinessCode);
    }

    
    /**
     * 获取非终态
     * @return
     */
    public static List<String> getNotFinalStatus(){
        List<AutoAdjustStatusEnum> autoAdjustStatusEnums = Arrays.asList(AutoAdjustStatusEnum.values());
        return autoAdjustStatusEnums.stream()
                .filter(autoAdjustStatusEnum -> !autoAdjustStatusEnum.getFinal())
                .map(AutoAdjustStatusEnum::name)
                .collect(Collectors.toList());
    }

    /**
     * 系统自动调增成功状态
     */
    public static List<String> AUTO_SUCCESS_STATUS = Lists.newArrayList(PART_SUCCESS.getValue(), SUCCESS.getValue());
    

}
