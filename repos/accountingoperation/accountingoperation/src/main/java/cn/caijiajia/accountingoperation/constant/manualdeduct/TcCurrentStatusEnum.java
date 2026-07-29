package cn.caijiajia.accountingoperation.constant.manualdeduct;

import cn.caijiajia.accountingoperation.common.constants.IEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: 甜橙返回还款状态-枚举
 * @author: xiajiyun
 * @createDate: 2021-08-12 6:28 下午
 */
public enum TcCurrentStatusEnum implements IEnum<String> {

    REPAY_FAIL("REPAY_FAIL", "还款失败"),
    REPAY_SUCCESS("REPAY_SUCCESS", "还款成功"),
    PROCESSING("PROCESSING", "还款中"),
    ;
    private final String value;
    private final String desc;


    TcCurrentStatusEnum(String value, String desc) {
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


    private static Map<String, TcCurrentStatusEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(TcCurrentStatusEnum.values())
                .forEach(demoEnum -> mappings.put(demoEnum.getValue(), demoEnum));

    }

    public static TcCurrentStatusEnum resolve(String accountBusinessCode) {
        return mappings.get(accountBusinessCode);
    }

    /**
     * 校验终态
     * @param statusList
     */
    public static void checkStatus(List<String> statusList){
        statusList.forEach(s -> {
            if(!REPAY_FAIL.getValue().equals(s) && !REPAY_SUCCESS.getValue().equals(s)){
                throw new CjjClientException(9999, "还款状态非终态");
            }
        });
    }

    /**
     * 转化自己的还款状态
     * @param statusList
     * @return
     */
    public static ManualDeductResultEnum conversionRepayStatus(List<String> statusList){
        int size = statusList.size();

        // 还款失败
        List<String> collect = statusList.stream().filter(s -> REPAY_FAIL.name().equals(s)).collect(Collectors.toList());
        if(size == collect.size()){
            return ManualDeductResultEnum.FAILURE;
        }

        // 还款成功
        List<String> collect2 = statusList.stream()
                .filter(s -> REPAY_SUCCESS.name().equals(s)).collect(Collectors.toList());
        if (size == collect2.size()){
            return ManualDeductResultEnum.SUCCESS;
        }

        // 部分还款成功
        return ManualDeductResultEnum.PART_SUCCESS;
    }


}
